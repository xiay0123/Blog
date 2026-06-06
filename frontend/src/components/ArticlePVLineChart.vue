<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import { useDark } from '@vueuse/core'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { init, use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'

use([LineChart, GridComponent, TooltipComponent, CanvasRenderer])

const props = defineProps({
  dates: { type: Array, default: () => [] },
  counts: { type: Array, default: () => [] },
})

const chartRef = ref(null)
let chart = null
let resizeObserver = null
const isDark = useDark()

const isEmpty = computed(() => !props.dates || props.dates.length === 0 || props.counts.every(c => c === 0))

function getLast7Days() {
  const days = []
  const now = new Date()
  for (let i = 6; i >= 0; i--) {
    const d = new Date(now)
    d.setDate(d.getDate() - i)
    days.push(`${d.getMonth() + 1}/${d.getDate()}`)
  }
  return days
}

function initChart() {
  if (!chartRef.value) return
  chart = init(chartRef.value)
  updateChart()
}

function updateChart() {
  if (!chart) return
  const dark = isDark.value
  const dates = isEmpty.value ? getLast7Days() : props.dates
  const counts = isEmpty.value ? [0, 0, 0, 0, 0, 0, 0] : props.counts

  chart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: dark ? 'rgba(17,24,39,0.95)' : 'rgba(255,255,255,0.95)',
      borderColor: dark ? '#374151' : '#e5e7eb',
      borderWidth: 1,
      textStyle: { color: dark ? '#f9fafb' : '#111827', fontSize: 12 },
      padding: [8, 12],
      formatter: function (params) {
        const p = params[0]
        return `<span style="color:#6b7280">${p.name}</span><br/><span style="color:#2563eb;font-weight:600">${p.value}</span> 次访问`
      },
    },
    grid: { top: 25, right: 20, bottom: 30, left: 45 },
    xAxis: {
      type: 'category', data: dates,
      axisLine: { lineStyle: { color: dark ? '#374151' : '#e5e7eb' } },
      axisTick: { show: false },
      axisLabel: { color: dark ? '#6b7280' : '#9ca3af', fontSize: 10, fontFamily: 'DM Sans, sans-serif', margin: 12 },
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false }, axisTick: { show: false },
      splitLine: { lineStyle: { color: dark ? '#1f2937' : '#f3f4f6', type: [4, 4] } },
      axisLabel: { color: dark ? '#6b7280' : '#9ca3af', fontSize: 10, fontFamily: 'DM Sans, sans-serif' },
      minInterval: 1,
    },
    series: [{
      type: 'line', data: counts, smooth: 0.4,
      symbol: 'circle', symbolSize: isEmpty.value ? 0 : 7, showSymbol: !isEmpty.value,
      lineStyle: {
        color: isEmpty.value ? (dark ? '#374151' : '#e5e7eb') : '#2563eb',
        width: isEmpty.value ? 1.5 : 2.5, cap: 'round',
      },
      itemStyle: { color: '#2563eb', borderColor: dark ? '#111827' : '#fff', borderWidth: 2 },
      areaStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: isEmpty.value
            ? [{ offset: 0, color: dark ? 'rgba(55,65,81,0.08)' : 'rgba(229,231,235,0.08)' }, { offset: 1, color: 'transparent' }]
            : [{ offset: 0, color: dark ? 'rgba(96,165,250,0.2)' : 'rgba(37,99,235,0.15)' }, { offset: 0.5, color: dark ? 'rgba(96,165,250,0.06)' : 'rgba(37,99,235,0.05)' }, { offset: 1, color: 'transparent' }],
        },
      },
      emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(37,99,235,0.3)' } },
    }],
  })
}

function handleResize() { chart?.resize() }

onMounted(() => {
  initChart()
  window.addEventListener('resize', handleResize)
  if (chartRef.value) {
    resizeObserver = new ResizeObserver(() => chart?.resize())
    resizeObserver.observe(chartRef.value)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  resizeObserver?.disconnect()
  if (chart) { chart.dispose(); chart = null }
})

watch(() => [props.dates, props.counts], updateChart, { deep: true })
watch(isDark, updateChart)
</script>

<template>
  <div class="relative">
    <div ref="chartRef" class="w-full h-[250px]" />
    <div v-if="isEmpty" class="absolute inset-0 flex items-center justify-center pointer-events-none">
      <div class="text-center">
        <svg class="mx-auto mb-2 text-gray-300 dark:text-gray-600" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1"><polyline points="22,12 18,12 15,21 9,3 6,12 2,12"/></svg>
        <p class="text-xs text-gray-400">暂无访问数据</p>
      </div>
    </div>
  </div>
</template>
