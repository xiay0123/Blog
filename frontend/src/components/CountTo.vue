<script setup>
import { ref, watch, onMounted } from 'vue'
const props = defineProps({ endVal: { type: Number, default: 0 }, duration: { type: Number, default: 1500 } })
const display = ref(0)
let raf = null

function animate(start, end, dur) {
  const t0 = performance.now()
  function tick(now) {
    const p = Math.min((now - t0) / dur, 1)
    display.value = Math.round(start + (end - start) * (1 - Math.pow(1 - p, 3)))
    if (p < 1) raf = requestAnimationFrame(tick)
  }
  if (raf) cancelAnimationFrame(raf)
  raf = requestAnimationFrame(tick)
}

onMounted(() => animate(0, props.endVal, props.duration))
watch(() => props.endVal, (n, o) => animate(o || 0, n, props.duration))
</script>

<template><span>{{ display }}</span></template>
