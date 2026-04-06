# Hyper `h/navigate` Repro

This is a tiny standalone Clojure project that reproduces two `hyper.core/navigate` behaviors:

1. Scroll position carries from one page to the next when navigating with `h/navigate`.
2. `Cmd+Click` on macOS or `Ctrl+Click` on Windows/Linux does not open the link in a new tab.

The app has two pages:

- `http://localhost:4000/a`
- `http://localhost:4000/b`

Each page is intentionally long and includes one `h/navigate` link near the top and one near the bottom.

## Run From The REPL

Start a REPL in this directory, then evaluate:

```clojure
(require '[hyper-navigate-repro.app :as app] :reload)
(app/start!)
```

Open `http://localhost:4000/a`.

To stop or restart from the REPL:

```clojure
(app/stop!)
(app/restart!)
```

## Run From The Command Line

```bash
clojure -M -m hyper-navigate-repro.app
```

Then open `http://localhost:4000/a`.

## Manual Reproduction

### Issue 1: Scroll State Persists Across Pages

1. Open `http://localhost:4000/a`.
2. Scroll close to the bottom of page A.
3. Click the bottom `Go to page B` link.
4. Observe that page B loads at `http://localhost:4000/b`.
5. Observe that the browser stays near the previous scroll position instead of resetting to the top of page B.

### Issue 2: Modifier Click Does Not Open A New Tab

1. Open either page A or page B.
2. Hold `Cmd` and click one of the `h/navigate` links on macOS.
3. Hold `Ctrl` and click one of the `h/navigate` links on Windows or Linux.
4. Observe that the expected browser behavior of opening the link in a new tab does not happen.

## Notes

This project is meant to demonstrate the current behavior only. It does not include a workaround or fix.
