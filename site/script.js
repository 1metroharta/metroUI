(() => {
  const formatTime = (date) => {
    const h = String(date.getHours()).padStart(2, "0");
    const m = String(date.getMinutes()).padStart(2, "0");
    return `${h}:${m}`;
  };

  const heroClock = document.querySelector(".home-time");
  const mockClock = document.getElementById("mockClock");
  const demoClock = document.getElementById("demoClock");
  const tick = () => {
    const now = new Date();
    const value = formatTime(now);
    if (mockClock) mockClock.textContent = value;
    if (demoClock) demoClock.textContent = value;
    if (heroClock) {
      const ampm = heroClock.querySelector("span");
      heroClock.firstChild.textContent = value;
      if (ampm) ampm.textContent = now.getHours() < 12 ? "AM" : "PM";
    }
  };
  tick();
  setInterval(tick, 15_000);

  const chips = document.querySelectorAll("#clockChips button");
  const styleClasses = ["glass", "neon", "gradient", "outline", "serif", "mono", "flip", "rainbow", "retro", "hero", "thin", "digits"];
  chips.forEach((chip) => {
    chip.addEventListener("click", () => {
      chips.forEach((c) => c.classList.remove("active"));
      chip.classList.add("active");
      if (!demoClock) return;
      demoClock.classList.remove(...styleClasses);
      demoClock.classList.add(chip.dataset.style);
    });
  });

  document.querySelectorAll('a[href^="#"]').forEach((link) => {
    link.addEventListener("click", (event) => {
      const id = link.getAttribute("href");
      const target = id && id.length > 1 ? document.querySelector(id) : null;
      if (target) {
        event.preventDefault();
        target.scrollIntoView({ behavior: "smooth", block: "start" });
      }
    });
  });
})();
