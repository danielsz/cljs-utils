(ns cljs-utils.compilers.hicada
  (:refer-clojure :exclude [compile])
  (:require [hicada.compiler :refer [compile]]))

(defmacro html
  "Compile one hiccup form into React elements at macroexpansion time.

  `body` must be a hiccup form that hicada can analyze at compile time,
  for example:

    (html [:section.card {:on-click handle-click
                          :style {:background-color bg}}
            [:* (for [item items]
                  [:> Item {:key (:id item)} (:label item)])]])

  The macro emits calls to `js/React.createElement`, so a global
  `js/React` must exist at runtime. With npm React, require it as a
  module and expose it before rendering:

    (set! js/React react)

  The empty options map keeps hicada's defaults: `js/React.createElement`,
  `:array-children? false` (multiple children are passed as ordinary
  arguments, not as one array), and no transform. The empty handlers map
  keeps the default special tags `[:* ...]` for React fragments and
  `[:> Component attrs ...]` for React components.

  Hiccup attribute rules:
  - Keyword attribute keys are converted from kebab-case to camelCase:
    `:on-click` -> `onClick`, `:form-target` -> `formTarget`.
  - String keys are not converted: `{\"on-click\" ...}` stays unchanged.
  - `:class` becomes `className`; `:for` becomes `htmlFor`.
  - `:aria-*` and `:data-*` keys are left as-is.
  - Keys inside `:style` maps are recursively camelCased.
  - Hiccup shorthand such as `:div.foo#bar` is supported; `:key` and
    `:ref` are passed as React's separate createElement arguments.
  - Controlled inputs are not wrapped; manage `:value` and `:on-change`
    explicitly.

  Hiccup appearing literally in `body` is compiled, including inside
  forms such as `let`, `if`, `when`, `for`, `cond`, and `case`. A function
  call that returns hiccup at runtime is not recompiled; call `html` in
  that helper instead. `for` remains a normal sequence, so render keys
  with `:key`. Use `[:* ...]` for multiple top-level siblings.

  `&env` is forwarded to hicada."
  [body]
  (compile body {} {} &env))


