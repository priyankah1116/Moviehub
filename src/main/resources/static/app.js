const state = {
  token: localStorage.getItem("token") || "",
};

const views = ["authView", "dashboardView", "watchlistView", "recommendationsView", "omdbView"];

function showMessage(msg, isError = false) {
  const box = document.getElementById("messageBox");
  box.textContent = msg;
  box.classList.remove("hidden");
  box.style.borderColor = isError ? "#991b1b" : "#334155";
  box.style.background = isError ? "#450a0a" : "#1e293b";
  setTimeout(() => box.classList.add("hidden"), 3000);
}

function showView(viewId) {
  views.forEach(v => document.getElementById(v).classList.add("hidden"));
  document.getElementById(viewId).classList.remove("hidden");
}

function openVideoModal(title) {
  const modal = document.getElementById("videoModal");
  const iframe = document.getElementById("demoVideo");
  const titleEl = document.getElementById("videoTitle");
  
  titleEl.textContent = title + " - Demonstration";
  
  modal.classList.remove("hidden");
  
  // Use a highly reliable YouTube embed video (Big Buck Bunny) with autoplay
  iframe.src = "https://www.youtube.com/embed/aqz-KE-bpKQ?autoplay=1";
}

function toggleAuthForm(type) {
  const container = document.getElementById("authFormsContainer");
  const loginForm = document.getElementById("loginForm");
  const registerForm = document.getElementById("registerForm");
  const heroTitle = document.querySelector(".hero-title");
  const heroActions = document.getElementById("heroActions");

  container.classList.remove("hidden");
  heroTitle.classList.add("hidden");
  heroActions.classList.add("hidden");

  if (type === 'login') {
    loginForm.classList.remove("hidden");
    registerForm.classList.add("hidden");
  } else {
    registerForm.classList.remove("hidden");
    loginForm.classList.add("hidden");
  }
}

function resetAuthView() {
  document.getElementById("authFormsContainer").classList.add("hidden");
  document.querySelector(".hero-title").classList.remove("hidden");
  document.getElementById("heroActions").classList.remove("hidden");
}

function closeVideoModal() {
  const modal = document.getElementById("videoModal");
  const iframe = document.getElementById("demoVideo");
  
  // Clear the iframe src to instantly stop playback
  iframe.src = "";
  modal.classList.add("hidden");
}

function authHeaders() {
  return {
    "Content-Type": "application/json",
    "Authorization": `Bearer ${state.token}`,
  };
}

async function api(path, options = {}) {
  const res = await fetch(path, options);
  if (!res.ok) {
    let err = "Request failed";
    try {
      err = await res.text();
    } catch (_) {
      err = "Request failed";
    }
    throw new Error(err);
  }
  const contentType = res.headers.get("content-type") || "";
  if (contentType.includes("application/json")) {
    return res.json();
  }
  return null;
}

function movieCard(movie, withActions = true) {
  const div = document.createElement("div");
  div.className = "movie-card";

  const overlay = document.createElement("div");
  overlay.className = "movie-overlay";
  overlay.innerHTML = `
    <strong>${movie.title || "Untitled"}</strong>
    <span class="movie-meta">${movie.releaseYear || "N/A"} • ${movie.genre || "N/A"}</span>
    <span class="movie-meta">★ ${Number(movie.avgRating || 0).toFixed(1)}</span>
  `;

  if (movie.title) {
    fetch(`https://www.omdbapi.com/?apikey=983f6e17&t=${encodeURIComponent(movie.title)}`)
      .then(res => res.json())
      .then(data => {
        if (data && data.Poster && data.Poster !== "N/A") {
          div.style.backgroundImage = `url('${data.Poster}')`;
        } else {
          div.classList.add("no-poster");
          const fallback = document.createElement("div");
          fallback.className = "fallback-title";
          fallback.textContent = movie.title;
          div.appendChild(fallback);
        }
      })
      .catch(err => console.error("Could not fetch poster", err));
  } else {
    div.classList.add("no-poster");
    const fallback = document.createElement("div");
    fallback.className = "fallback-title";
    fallback.textContent = movie.title;
    div.appendChild(fallback);
  }

  if (withActions) {
    const ribbon = document.createElement("div");
    ribbon.className = "watchlist-ribbon";
    ribbon.innerHTML = `<svg viewBox="0 0 24 24" fill="currentColor"><path d="M17 3H7c-1.1 0-1.99.9-1.99 2L5 21l7-3 7 3V5c0-1.1-.9-2-2-2z"/></svg>`;
    ribbon.title = "Add to Watchlist";
    ribbon.onclick = (e) => {
      e.stopPropagation();
      addToWatchlist(movie.id);
      ribbon.classList.add("added");
    };
    div.appendChild(ribbon);

    const actions = document.createElement("div");
    actions.className = "actions";

    const rateBtn = document.createElement("button");
    rateBtn.textContent = "Rate Movie";
    rateBtn.onclick = async (e) => {
      e.stopPropagation();
      const stars = prompt("Rate this movie from 1 to 5");
      if (!stars) return;
      await rateMovie(movie.id, Number(stars));
    };

    actions.appendChild(rateBtn);
    overlay.appendChild(actions);
  }

  div.appendChild(overlay);

  // Open modal when clicking the card itself
  div.onclick = () => openVideoModal(movie.title);

  return div;
}

async function register(e) {
  e.preventDefault();
  try {
    const payload = {
      name: document.getElementById("registerName").value,
      email: document.getElementById("registerEmail").value,
      password: document.getElementById("registerPassword").value,
    };
    const data = await api("/api/auth/register", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    state.token = data.token;
    localStorage.setItem("token", state.token);
    initLoggedInUI();
    showMessage("Registration successful");
  } catch (err) {
    showMessage(`Register failed: ${err.message}`, true);
  }
}

async function login(e) {
  e.preventDefault();
  try {
    const payload = {
      email: document.getElementById("loginEmail").value,
      password: document.getElementById("loginPassword").value,
    };
    const data = await api("/api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    state.token = data.token;
    localStorage.setItem("token", state.token);
    initLoggedInUI();
    showMessage("Login successful");
  } catch (err) {
    showMessage(`Login failed: ${err.message}`, true);
  }
}

function logout() {
  state.token = "";
  localStorage.removeItem("token");
  document.getElementById("navLinks").classList.add("hidden");
  showView("authView");
}

async function loadMovies() {
  try {
    const query = document.getElementById("searchQuery").value.trim();
    const params = new URLSearchParams();
    if (query) params.append("query", query);
    const url = `/api/movies${params.toString() ? `?${params.toString()}` : ""}`;
    const movies = await api(url, { headers: authHeaders() });
    const list = document.getElementById("moviesList");
    list.innerHTML = "";
    if (!movies.length) {
      list.innerHTML = "<p class='muted'>No movies found.</p>";
      return;
    }
    movies.forEach(m => list.appendChild(movieCard(m)));
  } catch (err) {
    showMessage(`Movies load failed: ${err.message}`, true);
  }
}

async function rateMovie(movieId, stars) {
  if (stars < 1 || stars > 5) {
    showMessage("Stars must be between 1 and 5", true);
    return;
  }
  try {
    await api("/api/ratings", {
      method: "POST",
      headers: authHeaders(),
      body: JSON.stringify({ movieId, stars }),
    });
    showMessage("Rating submitted");
    await loadMovies();
  } catch (err) {
    showMessage(`Rating failed: ${err.message}`, true);
  }
}

async function addToWatchlist(movieId) {
  try {
    await api(`/api/watchlist/${movieId}`, {
      method: "POST",
      headers: authHeaders(),
    });
    showMessage("Added to watchlist");
  } catch (err) {
    showMessage(`Watchlist add failed: ${err.message}`, true);
  }
}

async function loadWatchlist() {
  try {
    const items = await api("/api/watchlist", { headers: authHeaders() });
    const list = document.getElementById("watchlistList");
    list.innerHTML = "";
    if (!items.length) {
      list.innerHTML = "<p class='muted'>Your watchlist is empty.</p>";
      return;
    }

    items.forEach(item => {
      const card = movieCard(item.movie, false);
      const actions = document.createElement("div");
      actions.className = "actions";
      const removeBtn = document.createElement("button");
      removeBtn.textContent = "Remove";
      removeBtn.onclick = async () => {
        await api(`/api/watchlist/${item.movie.id}`, {
          method: "DELETE",
          headers: authHeaders(),
        });
        await loadWatchlist();
      };
      actions.appendChild(removeBtn);
      card.appendChild(actions);
      list.appendChild(card);
    });
  } catch (err) {
    showMessage(`Watchlist load failed: ${err.message}`, true);
  }
}

async function loadRecommendations() {
  try {
    const movies = await api("/api/recommendations/me", { headers: authHeaders() });
    const list = document.getElementById("recommendationsList");
    list.innerHTML = "";
    if (!movies.length) {
      list.innerHTML = "<p class='muted'>Rate some movies first to improve recommendations.</p>";
      return;
    }
    movies.forEach(m => list.appendChild(movieCard(m, false)));
  } catch (err) {
    showMessage(`Recommendations failed: ${err.message}`, true);
  }
}

async function searchOmdb() {
  try {
    const title = document.getElementById("omdbTitle").value.trim();
    if (!title) {
      showMessage("Enter a title for OMDb search", true);
      return;
    }
    const data = await api(`/api/omdb/search?title=${encodeURIComponent(title)}`, {
      headers: authHeaders(),
    });
    const list = document.getElementById("omdbList");
    list.innerHTML = "";
    const results = data.Search || [];
    if (!results.length) {
      list.innerHTML = "<p class='muted'>No OMDb results found.</p>";
      return;
    }
    results.forEach(item => {
      const card = document.createElement("div");
      card.className = "movie-card";
      
      const overlay = document.createElement("div");
      overlay.className = "movie-overlay";
      overlay.innerHTML = `
        <strong>${item.Title}</strong>
        <span class="movie-meta">${item.Year || "N/A"} • ${item.Type || "N/A"}</span>
      `;
      
      if (item.Poster && item.Poster !== "N/A") {
        card.style.backgroundImage = `url('${item.Poster}')`;
      } else {
        card.classList.add("no-poster");
        const fallback = document.createElement("div");
        fallback.className = "fallback-title";
        fallback.textContent = item.Title;
        card.appendChild(fallback);
      }

      card.appendChild(overlay);
      card.onclick = () => openVideoModal(item.Title);
      list.appendChild(card);
    });
  } catch (err) {
    showMessage(`OMDb search failed: ${err.message}`, true);
  }
}

function initLoggedInUI() {
  document.getElementById("navLinks").classList.remove("hidden");
  showView("dashboardView");
  loadMovies();
}

function bindEvents() {
  document.getElementById("registerForm").addEventListener("submit", register);
  document.getElementById("loginForm").addEventListener("submit", login);
  document.getElementById("logoutBtn").addEventListener("click", logout);
  document.getElementById("searchBtn").addEventListener("click", loadMovies);
  document.getElementById("refreshRecommendationsBtn").addEventListener("click", loadRecommendations);
  document.getElementById("omdbSearchBtn").addEventListener("click", searchOmdb);
  document.getElementById("closeVideoBtn").addEventListener("click", closeVideoModal);

  // Close modal when clicking outside the content
  document.getElementById("videoModal").addEventListener("click", (e) => {
    if (e.target.id === "videoModal") {
      closeVideoModal();
    }
  });

  document.querySelectorAll(".nav-btn[data-view]").forEach(btn => {
    btn.addEventListener("click", async () => {
      const view = btn.getAttribute("data-view");
      showView(view);
      if (view === "dashboardView") await loadMovies();
      if (view === "watchlistView") await loadWatchlist();
      if (view === "recommendationsView") await loadRecommendations();
    });
  });
}

function init() {
  bindEvents();
  if (state.token) {
    initLoggedInUI();
  } else {
    showView("authView");
  }
}

init();
