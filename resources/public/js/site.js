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

// ---------- The guide's sidebar: folded on small screens ----------

const topics = document.querySelector(".contents details");
if (topics) {
  // The width from which site.css puts the sidebar beside the text
  const wide = matchMedia("(min-width: 60rem)");
  const fold = () => { topics.open = wide.matches; };
  wide.addEventListener("change", fold);
  fold();
}

// ---------- Search ----------

const search = document.querySelector(".search");
if (search) {
  const input = search.querySelector("input");
  const results = search.querySelector(".results");
  const status = results.querySelector("p");
  const list = results.querySelector("ul");
  let index;

  // Loaded when first needed, and again after a failure
  const load = () => index ??= fetch(search.dataset.index)
    .then(response => {
      if (!response.ok) throw new Error(response.status);
      return response.json();
    })
    .catch(error => { index = undefined; throw error; });

  const score = (entry, words) => {
    const title = entry.title.toLowerCase();
    const text = `${entry.page} ${entry.text}`.toLowerCase();
    let total = 0;
    for (const word of words) {
      const name = title.replace(/^\w+\//, "");
      if (title === word || name === word) total += 20;
      else if (name.startsWith(word)) total += 10;
      else if (title.includes(word)) total += 6;
      // The more often, the likelier that it is the subject
      else if (text.includes(word)) total += Math.min(text.split(word).length - 1, 5);
      else return 0;
    }
    return total;
  };

  const item = ({ title, page, url }) => {
    const li = document.createElement("li");
    const a = document.createElement("a");
    const strong = document.createElement("strong");
    const span = document.createElement("span");
    a.href = url;
    strong.textContent = title;
    span.textContent = page;
    a.append(strong, span);
    li.append(a);
    return li;
  };

  const close = () => { results.hidden = true; };

  const update = async () => {
    const query = input.value;
    const words = query.toLowerCase().split(/[\s()"]+/).filter(Boolean);
    if (!words.length) return close();
    let entries;
    try {
      entries = await load();
    } catch {
      list.replaceChildren();
      status.textContent = "The search could not be loaded.";
      results.hidden = false;
      return;
    }
    if (query !== input.value) return; // typed on while loading
    const found = entries
      .map(entry => [score(entry, words), entry])
      .filter(([points]) => points > 0)
      .sort((a, b) => b[0] - a[0])
      .slice(0, 8);
    list.replaceChildren(...found.map(([, entry]) => item(entry)));
    status.textContent = found.length ? "Best matches" : "Nothing found";
    results.hidden = false;
  };

  input.addEventListener("input", update);
  input.addEventListener("focus", update);
  search.addEventListener("keydown", event => {
    const links = [...list.querySelectorAll("a")];
    const at = links.indexOf(document.activeElement);
    if (event.key === "Escape") {
      input.focus();
      close();
    } else if (event.key === "Enter" && at < 0 && !results.hidden && links.length) {
      links[0].click();
      close();
    } else if (event.key === "ArrowDown" && !results.hidden && links.length) {
      links[Math.min(at + 1, links.length - 1)].focus();
    } else if (event.key === "ArrowUp" && at >= 0) {
      (links[at - 1] ?? input).focus();
    } else return;
    event.preventDefault();
  });
  list.addEventListener("click", close);
  addEventListener("click", event => { if (!search.contains(event.target)) close(); });
  search.addEventListener("focusout", event => {
    if (event.relatedTarget && !search.contains(event.relatedTarget)) close();
  });
  addEventListener("keydown", event => {
    if (event.key === "/" && !event.ctrlKey && !event.metaKey && !event.altKey
        && !event.target.closest("input, textarea, select")) {
      event.preventDefault();
      input.focus();
    }
  });
  search.hidden = false;
}

// ---------- Tables that sort by a click on a header ----------

for (const table of document.querySelectorAll("[data-sortable]")) {
  const headers = [...table.tHead.rows[0].cells];
  headers.forEach((th, column) => {
    const button = document.createElement("button");
    button.type = "button";
    button.append(...th.childNodes);
    th.append(button);
    button.addEventListener("click", () => {
      const value = row => row.cells[column].dataset.value;
      const numeric = !Number.isNaN(Number(value(table.tBodies[0].rows[0])));
      const now = th.getAttribute("aria-sort");
      const descending = now ? now === "ascending" : numeric;
      const compare = (a, b) => numeric ? value(a) - value(b) : value(a).localeCompare(value(b));
      const rows = [...table.tBodies[0].rows]
        .sort((a, b) => descending ? compare(b, a) : compare(a, b));
      table.tBodies[0].append(...rows);
      headers.forEach(other => other.removeAttribute("aria-sort"));
      th.setAttribute("aria-sort", descending ? "descending" : "ascending");
    });
  });
}

// ---------- The guide's sidebar: mark the section being read ----------

const tocLinks = [...document.querySelectorAll(".contents a[href^='#']")];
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

// ---------- The :as-of demo ----------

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
