(ns cljs-utils.compilers.hicada
  #?(:clj (:refer-clojure :exclude [compile])
     :cljs (:require [cljs-utils.react]))
  #?(:clj (:require [hicada.compiler :as h])))

#?(:clj
   (def ^:private config
     {:create-element 'cljs-utils.react/create-element}))

#?(:clj
   (def ^:private handlers
     {:* (fn [_ attrs & children]
           (if (map? attrs)
             ['cljs-utils.react/fragment attrs children]
             ['cljs-utils.react/fragment {} (cons attrs children)]))}))

#?(:clj
   (defmacro html
  "Compile one hiccup form into React elements at macroexpansion time.

  `body` must be a hiccup form that hicada can analyze at compile time,
  for example:

    (html [:section.card {:on-click handle-click
                          :style {:background-color bg}}
            [:* (for [item items]
                  [:> Item {:key (:id item)} (:label item)])]])

  Expansion emits calls to `cljs-utils.react/create-element` and
  `cljs-utils.react/fragment`. The `cljs-utils.compilers.hicada` namespace
  requires `cljs-utils.react` on the ClojureScript side, so requiring the
  macro also brings in its React runtime support. No global `js/React` is
  required.

  Require the macro with `:include-macros true` so both the macro and its
  runtime namespace are loaded:

    (:require [cljs-utils.compilers.hicada :refer [html] :include-macros true])

  `cljs-utils.react` requires the npm `react` module through the `"react"`
  string require, which works with shadow-cljs and with the standard
  ClojureScript compiler when JavaScript modules are bundled (for example
  webpack with `:target :bundle`). Consumer projects must install `react`
  via npm.

  The `config` map only overrides hicada's `:create-element`, keeping its
  other defaults such as `:array-children? false` (multiple children are
  passed as ordinary arguments, not as one array) and no transform. The
  `handlers` map keeps `[:> Component attrs ...]` for React components and
  overrides `[:* ...]` so React fragments compile to
  `cljs-utils.react/fragment`.

  Hiccup attribute rules:
  - Keyword attribute keys are converted from kebab-case to camelCase:
    `:on-click` -> `onClick`, `:form-target` -> `formTarget`.
  - String keys are not converted: `{\"on-click\" ...}` stays unchanged.
  - `:class` becomes `className`; `:for` becomes `htmlFor`.
  - `:aria-*` and `:data-*` keys are left as-is.
  - Keys inside `:style` maps are recursively camelCased.
  - Hiccup shorthand such as `:div.foo#bar` is supported; `:key` and
    `:ref` are passed to React as separate createElement arguments.

  Hiccup appearing literally in `body` is compiled, including inside
  forms such as `let`, `if`, `when`, `for`, `cond`, and `case`. A function
  call that returns hiccup at runtime is not recompiled; call `html` in
  that helper instead. `for` remains a normal sequence, so render keys
  with `:key`. Use `[:* ...]` for multiple top-level siblings.

  `&env` is forwarded to hicada."
  [body]     
     (h/compile body
             config
             handlers
             &env)))
