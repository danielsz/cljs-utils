# cljs-utils

ClojureScript utilities for browser applications and React interop: a
hiccup-to-React `html` macro, hooks, error boundaries, storage helpers, and
small development conveniences.

Consumer code requires React directly as `["react" :as react]` from npm, so no
global `js/React` is required. This works with shadow-cljs and with the standard
ClojureScript compiler when JavaScript modules are bundled (for example webpack
with `:target :bundle`).

## Installation

Add the dependency to your `deps.edn`:

```clojure
org.danielsz/cljs-utils {:mvn/version "1.0.1"}
```

### React dependency

`cljs-utils` resolves React through the npm `react` module, and your own
namespaces should require it directly:

```clojure
(:require ["react" :as react])
```

Install React from npm:

```sh
npm install react
```

In a browser build, also install `react-dom` and use `react-dom/client` for
mounting. This works with shadow-cljs and with the standard ClojureScript
compiler when JavaScript modules are bundled (for example webpack with
`:target :bundle`). Pure cljsjs/Figwheel builds are not supported.

## The `html` macro

`cljs-utils.compilers.hicada/html` compiles hiccup forms into React elements
at macroexpansion time. Require it with `:include-macros true`; this also
loads the library's internal runtime support:

```clojure
(ns my.app
  (:require [cljs-utils.compilers.hicada :refer [html] :include-macros true]))
```

Basic usage:

```clojure
(defn greeting [{:keys [name items]}]
  (html [:section.card
         [:h1 "Hello, " name]
         [:ul
          (for [item items]
            [:li {:key (:id item)} (:label item)])]]))
```

Special tags:

- `[:* ...]` renders multiple top-level siblings as a React fragment.
- `[:> Component props ...]` renders a React component (`Component` may be a
  function or class, e.g. `react/StrictMode` or your own component).
- `:key` and `:ref` are passed to React as separate `createElement` arguments.

Attribute rules:

- Keyword attribute keys are converted from kebab-case to camelCase:
  `:on-click` becomes `onClick`, `:form-target` becomes `formTarget`.
- String keys are left unchanged: `{"on-click" ...}` stays `"on-click"`.
- `:class` becomes `className`; `:for` becomes `htmlFor`.
- `:aria-*` and `:data-*` keys are left as-is.
- Keys inside `:style` maps are recursively camelCased.

Hiccup inside literal forms such as `let`, `if`, `when`, `for`, `cond`, and
`case` is compiled. A function that builds hiccup at runtime is not
recompiled; call `html` in that function instead. `for` returns a normal
sequence, so provide `:key` on rendered items.

## Using React

Require React directly in your namespaces. Mounting a component looks like
this:

```clojure
(ns my.app
  (:require ["react" :as react]
            ["react-dom/client" :refer [createRoot]]
            [cljs-utils.compilers.hicada :refer [html] :include-macros true]))

(defn mount [el]
  (let [root (createRoot el)]
    (.render root (react/createElement react/StrictMode nil (html [:> App {}])))))
```

`cljs-utils.react` is an internal namespace used by the `html` macro and the
library's React helpers; it is not part of the public consumer API.

## Hooks

`cljs-utils.react.hooks` provides hook helpers built on React hooks.

### `useLens`

Subscribes a component to one key of an atom:

```clojure
(ns my.app
  (:require [cljs-utils.react.hooks :refer [useLens]]
            [cljs-utils.compilers.hicada :refer [html] :include-macros true]))

(defonce app-state (atom {:count 0}))

(defn counter []
  (let [count (useLens app-state :count)]
    (html [:button {:on-click #(swap! app-state update :count inc)}
           "Count: " count])))
```

### `useWindowSize`

Returns `{:width ... :height ...}` and updates when the window resizes:

```clojure
(let [{:keys [width height]} (useWindowSize)]
  (html [:p width " × " height]))
```

## Error boundaries

`cljs-utils.react.error-boundary` provides React error-boundary helpers.

### `create-error-boundary`

Creates an error boundary element around children:

```clojure
(ns my.app
  (:require [cljs-utils.react.error-boundary :refer [create-error-boundary]]
            [cljs-utils.compilers.hicada :refer [html] :include-macros true]))

(defn safe-page []
  (create-error-boundary
    {:on-error-fn (fn [{:keys [error error-info]}]
                    (js/console.error "UI error:" error error-info))}
    (html [:> MyPage {}])))
```

Options:

- `:fallback-fn` — `(fn [error error-info reset-fn] react-element)`; defaults
  to a built-in fallback UI when omitted.
- `:on-error-fn` — `(fn [{:keys [error error-info component-stack]}])` called
  when an error is caught.
- `:reset-keys` — a vector of values; when it changes while the boundary is in
  an error state, the boundary resets.

### Other helpers

- `error-boundary` — returns the error-boundary class constructor for direct
  use.
- `make-error-boundary-class` — returns a class constructor with default
  options partially applied.
- `custom-fallback` — a ready-made `fallback-fn` that renders a minimal error
  panel.

## Browser helpers

`cljs-utils.core` contains small DOM and event helpers:

```clojure
(ns my.app
  (:require [cljs-utils.core :as utils]))
```

- `(dev-mode?)` / `(dev-mode? port)` — true on localhost or `.ngrok-free.app`,
  optionally matching a port.
- `(by-id id)` — `document.getElementById`.
- `(listen el type)` — listens for JS events and returns a core.async channel
  of events.
- `(events->chan el event-type)` / `(events->chan el event-type ch)` — same
  idea, with an optional channel to populate.
- `(set-interval delay f)` / `(clear-interval id)` — interval wrappers.
- `(mouse-loc->vec event)` — returns `[clientX clientY]`.
- `(show! id msg)` — appends a `<p>` with an HTML message to the element with
  the given id.
- `(to-slug s)` — lowercases and replaces whitespace runs with hyphens.
- `(form-data map)` — encodes a map as
  `application/x-www-form-urlencoded` data.

### Clojure-side helpers

`cljs-utils.core` also provides JVM/Clojure utilities:

- `(walk dirpath pattern)` — all files under `dirpath` whose name matches the
  regex `pattern`.
- `(slurp-glob root glob)` — reads and parses matching EDN files into a
  vector.
- `(slurp-edn root)` — macro form of `slurp-glob` for `.edn` files.

## Storage

`cljs-utils.localstorage` and `cljs-utils.sessionstorage` expose the same API
over the browser's `localStorage` / `sessionStorage`:

```clojure
(ns my.app
  (:require [cljs-utils.localstorage :as ls]))

(ls/set-item! "theme" "dark")
(ls/get-item "theme")            ;; => "dark"
(ls/get-item "missing" :default) ;; => :default

(ls/set-json-item! "prefs" {:theme "dark"})
(ls/get-json-item! "prefs")      ;; => {:theme "dark"}
```

Functions:

- `set-item!` / `get-item` / `remove-item!`
- `set-json-item!` / `get-json-item!` — serialize/deserialize EDN-like values
  via JSON, keywordizing returned map keys.

`get-item` supports an optional not-found value.

## Development and Portal

- `cljs-utils.dev` — requires `binaryage/devtools` and installs console
  formatting/preloads. Use it as a preload in a shadow-cljs or other
  ClojureScript development build.
- `cljs-utils.portal` — `(toggle)` opens/closes the Portal web UI and adds or
  removes `tap>` forwarding.

## License

Copyright © 2014 Daniel Szmulewicz

Distributed under the Eclipse Public License either version 1.0 or (at your
option) any later version.
