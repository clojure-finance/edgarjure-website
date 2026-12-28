# edgarjure Website

The website for [edgarjure](https://github.com/clojure-finance/edgarjure), a Clojure library for SEC EDGAR. A static site built with [Babashka](https://babashka.org) and [Hiccup](https://github.com/weavejester/hiccup): every page is a Clojure function that returns HTML.

## Development

The only requirement is Babashka 1.12.218 or newer. There are no dependencies to download: Hiccup and the preview's web server are built into it.

```bash
bb serve   # preview at http://localhost:3000/edgarjure-website/
bb test    # pages render, internal links resolve
bb build   # write the site to public/edgarjure-website/
```

`bb serve` shows the built files and rebuilds them when something in `src/`, `resources/` or `bb.edn` has changed, so refresh the browser to see an edit. If the build fails, the browser shows the error. For another port: `bb serve 3001`.

## Layout

- `bb.edn`: the tasks above
- `src/edgarjure_website/`
  - `config.clj`: base path, edgarjure's version, external addresses
  - `layout.clj`: page frame (head, top bar, footer) and code blocks
  - `home.clj`: the home page
  - `as_of.clj`: the home page's interactive demo of `:as-of` (its data and text)
  - `guide.clj`: the guide, one page with the most common tasks
  - `site.clj`: the map of pages, and the build
  - `serve.clj`: the preview
- `resources/public/`: files copied to the site as they are
  - `css/site.css`: all styles, plain CSS; colours are variables at the top and follow the system's light or dark setting
  - `js/site.js`: copy buttons, the guide's contents and the demo; the pages work without it
  - `img/`: images
- `test/`: the site's tests

### Adding a Page

1. Write a namespace with a function that returns `(layout/page {:title … :description … :path "/faq/" :body …})`, with the content as Hiccup in `:body`.
2. Add it to the map in `pages` in `site.clj`: `"/faq/" faq/page`.
3. If it belongs in the top bar, add `["FAQ" (url "/faq/")]` to `nav` in `layout.clj`.

Build internal addresses with `config/url`: it adds the base path, and `bb test` fails on a link without it.

### On an edgarjure Release

Set `version` in `config.clj`. The outputs on the home page and in the guide are from real runs, so run those snippets again with the new version and update what changed (also after Apple's new 10-K each autumn). The figures of the `:as-of` demo are in `as_of.clj`; they are history and change only if the library reads them differently.

## Deploying

`.github/workflows/deploy.yml` tests, builds and publishes the site with GitHub Pages at https://clojure-finance.github.io/edgarjure-website/. It runs on every push to `main` (except changes to only the README or LICENSE) and on demand from the Actions tab.

One-time setup: Settings → Pages → Source: "GitHub Actions".

The site expects to be served at `/edgarjure-website`, as GitHub Pages serves a project site. For another address, change `base-path` in `config.clj` (`""` for a site at the root of its own domain) and the `path` of the upload in the workflow.

## License

Copyright © 2026 clojure-finance

Distributed under the [Apache License 2.0](LICENSE).
