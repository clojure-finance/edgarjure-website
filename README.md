# edgarjure Website

The website for [edgarjure](https://github.com/clojure-finance/edgarjure), a Clojure library for SEC EDGAR. A static site built with [Babashka](https://babashka.org) and [Hiccup](https://github.com/weavejester/hiccup): every page is a Clojure function that returns HTML.

## Development

The only requirement is Babashka 1.12.218 or newer. There are no dependencies to download: Hiccup and the preview's web server are built into it. Only `bb record` needs more: the Clojure CLI and Java 21 or newer.

```bash
bb serve   # preview at http://localhost:3000/edgarjure-website/
bb test    # pages render, internal links resolve, recorded outputs fit the examples
bb build   # write the site to public/edgarjure-website/
bb record  # run the examples and record their outputs
bb og-image  # redraw the picture for link previews (needs Chrome)
```

`bb serve` shows the built files and rebuilds them when something in `src/`, `examples/`, `resources/`, `bb.edn` or `deps.edn` has changed, so refresh the browser to see an edit. If the build fails, the browser shows the error. For another port: `bb serve 3001`.

## Layout

- `bb.edn`: the tasks above
- `deps.edn`: edgarjure's version, for the examples and for every page
- `examples/`: the code examples, one file per topic
  - `record.clj`: runs them against the live SEC site
  - `outputs.edn`: the recorded outputs, written by `bb record`
- `src/edgarjure_website/`
  - `config.clj`: base path, external addresses
  - `layout.clj`: page frame (head, top bar, footer), code blocks and examples with their output
  - `home.clj`: the home page
  - `as_of.clj`: the interactive demo of `:as-of` (its data and text)
  - `guide.clj`: the frame of the guide (sidebar, previous and next) and the order of its topics
  - `guide/`: the content, one namespace per topic
  - `search.clj`: the index behind the search box, written to `search.json`
  - `og_image.clj`: draws `img/preview.png`, the picture for link previews
  - `snippets.clj`: reads the examples and their outputs
  - `site.clj`: the map of pages, the sitemap, and the build
  - `serve.clj`: the preview
- `resources/public/`: files copied to the site as they are
  - `css/site.css`: all styles, plain CSS; colours are variables at the top and follow the system's light or dark setting
  - `js/site.js`: copy buttons, search, sortable tables, the guide's sidebar and the demo; the pages work without it
  - `img/`: images
- `test/`: the site's tests

### Adding a Page

1. Write a namespace with a function that returns `(layout/page {:title … :description … :path "/faq/" :body …})`, with the content as Hiccup in `:body`.
2. Add it to the map in `pages` in `site.clj`: `"/faq/" faq/page`.
3. If it belongs in the top bar, add `["FAQ" (url "/faq/")]` to `nav` in `layout.clj`.

Build internal addresses with `config/url`: it adds the base path, and `bb test` fails on a link without it.

### Adding a Topic to the Guide

Write a namespace in `guide/` with a `topic` map like its siblings, and add it to `topics` in `guide.clj`. The sidebar, the previous and next links and the home page's list follow from that.

### The Function Reference

`guide/reference.clj` describes every function and option in words; the names, arguments and defaults come from the library, as recorded by `bb record`. `bb test` fails when a function or an option has no description, so a new one in a release cannot be forgotten.

### Code Examples

Each file in `examples/` holds the snippets of one topic. A line `;;; id` begins a snippet, and `(layout/example "statements" "ratios")` shows it with its recorded output: a dataset as a table, anything else as text. After the id, `:no-output` hides the result and `:not-run` only shows the code. A new file also goes into `topics` in `snippets.clj`.

The download examples write to `data/filings` and `data/extracted`, which each recording empties first.

After a change, run `bb record` and commit `outputs.edn`; `bb test` fails while the two differ. The recorder sends the SEC a generic name and address; set `EDGAR_IDENTITY` to use your own.

### On an edgarjure Release

Set the version in `deps.edn`, run `bb record` and read the diff of `examples/outputs.edn`: the text around an example may have to follow, above all in `guide/study.clj`, on the home page and in `guide/compustat.clj`, which quote results. Do the same after Apple's new 10-K each autumn. The figures of the `:as-of` demo are in `as_of.clj`; they are history and change only if the library reads them differently.

## Deploying

`.github/workflows/deploy.yml` tests, builds and publishes the site with GitHub Pages at https://clojure-finance.github.io/edgarjure-website/. It runs on every push to `main` (except changes to only the README or LICENSE) and on demand from the Actions tab.

One-time setup: Settings → Pages → Source: "GitHub Actions".

The site expects to be served at `/edgarjure-website`, as GitHub Pages serves a project site. For another address, change `base-path` in `config.clj` (`""` for a site at the root of its own domain) and the `path` of the upload in the workflow.

## License

Copyright © 2026 clojure-finance

Distributed under the [Apache License 2.0](LICENSE).
