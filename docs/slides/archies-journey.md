---
theme: default
title: Archie's journey
info: Archie Diagnome, a unix wizard in a corporate world, and what archie does for her. One page.
transition: fade-out
layout: two-cols-header
layoutClass: gap-x-3 gap-y-3
class: text-sm min-w-0 flex flex-col
---

<div class="flex items-center justify-between gap-10">
<div>

# ✨ Archie's journey

Archie Diagnome thinks in pipes. Her enterprise thinks in pages, tickets, and steering committees.

</div>
<div class="shrink-0 rounded-lg overflow-hidden shadow-xl bg-[#1e1e2e] border border-gray-500 text-left">
<div class="flex items-center gap-1.5 px-3 py-1.5 bg-[#313244]">
<span class="w-2 h-2 rounded-full bg-red-400"></span><span class="w-2 h-2 rounded-full bg-yellow-400"></span><span class="w-2 h-2 rounded-full bg-green-400"></span>
<span class="ml-2 text-[9px] font-mono text-gray-400">archie@home: ~</span>
</div>
<pre v-pre class="!m-0 px-4 py-2 !bg-transparent font-mono text-[8px] leading-[1.15] text-green-300"><span class="text-gray-400">$</span> archie
      *      /\      *
            /* \           .
     .     / *  \     *
          /__&lt;3__\
        8d[0]-[0]b8       * . *
        8  \ uu /  8     /
  [v]   '  /|>&lt;|\-------*
  [v]     /_|01|_\
<span class="text-gray-400">$</span> <span class="animate-pulse">▌</span></pre>
</div>
</div>

::left::

<div class="flex-1 flex items-stretch gap-3">
<fieldset class="step flex-1">
<legend><span class="n bg-green-700 text-white">1</span> 🕳️ The trench</legend>

<!-- nugget: docs/adr/adr001-the-tool-and-its-stack.md#the-problem -->

</fieldset>
<div class="arrow" aria-hidden="true">→</div>
</div>

::right::

<div class="flex-1 flex">
<fieldset class="step flex-1">
<legend><span class="n bg-green-700 text-white">2</span> 🧙‍♀️ The spell</legend>
<div class="flex items-center gap-5">
<div class="w-52 shrink-0">

<!-- nugget: docs/adr/adr001-the-tool-and-its-stack.md#the-decision -->

</div>
<div class="flex-1 min-w-0 max-w-95">

<!-- nugget: docs/adr/adr001-the-tool-and-its-stack.md#from-scripts-to-a-tool -->

</div>
</div>
</fieldset>
</div>

::bottom::

<div class="flex justify-end"><div class="arrow w-7/12 text-center" aria-hidden="true">↓</div></div>
<fieldset class="step mt-1">
<legend><span class="n bg-green-700 text-white">3</span> 🏆 The treasure</legend>
<div class="text-xs">

<!-- nugget: docs/adr/adr001-the-tool-and-its-stack.md#impact -->

</div>
</fieldset>
<div class="arrow my-1" aria-hidden="true">↓</div>
<div class="text-center text-base opacity-80">One home for a text and a drawing, and Archie is home for dinner. 🍄</div>
<div class="text-center">
<a href="https://github.com/Mathmagicians/solution-architecture-tools/releases/latest" target="_blank" class="inline-block mt-2 px-8 py-2 rounded-full bg-green-700 text-base !text-white font-semibold !no-underline !border-none">I want Archie ✨</a>
</div>

<style>
/* a slide zoomed in its frontmatter loses its foot in the PDF: the layout is zoomed here */
.slidev-layout.two-cols-header {
  zoom: 0.75;
  grid-template-columns: 5fr 7fr;
  grid-template-rows: auto auto auto;
  align-content: space-between;
}

.step {
  min-width: 0;
  margin: 0;
  padding: 0.25rem 1rem 0.75rem;
  border: 1px solid color-mix(in srgb, currentColor 30%, transparent);
  border-radius: 0.75rem;
}

.step legend {
  padding: 0 0.5rem;
  font-size: 1.125rem;
  line-height: 1.75rem;
  font-weight: 600;
}

.step p {
  margin: 0;
}

.step :is(td, th) {
  padding: 0.2rem 0.6rem;
}

.n {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 1.5rem;
  height: 1.5rem;
  margin-right: 0.25rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 700;
}

.arrow {
  flex: none;
  align-self: center;
  font-size: 1.25rem;
  line-height: 1;
  opacity: 0.45;
}
</style>

---

# 🗺️ Every architect in a trench deserves a helpful gnome

<img src="/diagrams/archies-journey.svg" alt="Archie's journey: from her garden, into the trench, and home again" class="mx-auto mt-6 max-h-85 bg-white rounded-lg p-3" />

<div class="mt-4 text-sm opacity-80 text-center">

Written as text in `docs/diagrams`, drawn by `archie diagrams generate`.

</div>
