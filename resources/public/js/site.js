// Small additions to pages that also work without them.

// ---------- Copy buttons ----------

if (navigator.clipboard) {
  for (const block of document.querySelectorAll(".code")) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "copy";
    button.textContent = "Copy";
    button.addEventListener("click", async () => {
      try {
        await navigator.clipboard.writeText(block.querySelector("code").textContent);
        button.textContent = "Copied";
      } catch {
        button.textContent = "Copy failed";
      }
      setTimeout(() => { button.textContent = "Copy"; }, 1500);
    });
    block.append(button);
  }
}

// ---------- The guide's contents: mark the section being read ----------

const tocLinks = [...document.querySelectorAll(".contents a")];
if (tocLinks.length) {
  const sections = tocLinks.map(a => document.getElementById(a.hash.slice(1)));
  const mark = () => {
    const atEnd = innerHeight + scrollY >= document.documentElement.scrollHeight - 2;
    let current = sections.findLastIndex(s => s.getBoundingClientRect().top < innerHeight * 0.3);
    if (atEnd) current = sections.length - 1;
    tocLinks.forEach((a, i) => {
      if (i === current) a.setAttribute("aria-current", "true");
      else a.removeAttribute("aria-current");
    });
  };
  addEventListener("scroll", mark, { passive: true });
  addEventListener("resize", mark);
  mark();
}

// ---------- The home page's :as-of demo ----------

for (const demo of document.querySelectorAll("[data-asof]")) {
  const DAY = 86400000;
  const slider = demo.querySelector("input");
  const note = demo.querySelector(".note");
  const buttons = [...demo.querySelectorAll("[data-date]")];
  const bars = [...demo.querySelectorAll("[data-versions]")].map(el => ({
    el,
    versions: el.dataset.versions.split(";").map(v => v.split(" ")),
  }));

  const show = () => {
    // ISO dates compare correctly as strings
    const date = new Date(slider.value * DAY).toISOString().slice(0, 10);
    demo.querySelector(".date").textContent = date;
    slider.setAttribute("aria-valuetext", date);
    for (const { el, versions } of bars) {
      const known = versions.filter(([from]) => from <= date);
      const [, value, height] = known.at(-1) ?? [null, "not filed", "0%"];
      el.classList.toggle("unknown", known.length === 0);
      el.classList.toggle("restated", known.length > 1 && value !== known[0][1]);
      el.querySelector(".bar").style.height = height;
      el.querySelector(".value").textContent = value;
    }
    const current = buttons.findLast(b => b.dataset.date <= date);
    buttons.forEach(b => b.setAttribute("aria-pressed", b === current));
    if (note.textContent !== current.dataset.note) note.textContent = current.dataset.note;
  };

  slider.addEventListener("input", show);
  for (const button of buttons) {
    button.addEventListener("click", () => {
      slider.value = Date.parse(button.dataset.date) / DAY;
      show();
    });
  }
  demo.querySelector(".controls").hidden = false;
  show();
}
