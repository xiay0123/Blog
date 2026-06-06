<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import { useDark } from '@vueuse/core'
import { CustomChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { init, use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'

use([CustomChart, GridComponent, TooltipComponent, CanvasRenderer])

const props = defineProps({
  data: { type: [Array, Object], default: () => ({}) },
})

const chartRef = ref(null)
let chart = null
let resizeObserver = null
const isDark = useDark()

const isEmpty = computed(() => {
  if (Array.isArray(props.data)) return props.data.length === 0
  return !props.data || Object.keys(props.data).length === 0
})

function buildMonthGrid() {
  const months = []
  const now = new Date()
  for (let m = 5; m >= 0; m--) {
    const d = new Date(now.getFullYear(), now.getMonth() - m, 1)
    const year = d.getFullYear()
    const month = d.getMonth()
    const daysInMonth = new Date(year, month + 1, 0).getDate()
    const firstDay = d.getDay()
    const days = []
    for (let i = 0; i < firstDay; i++) days.push(null)
    for (let day = 1; day <= daysInMonth; day++) {
      const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`
      days.push({ date: dateStr, day })
    }
    months.push({ label: `${month + 1}月`, year, month, days })
  }
  return months
}

function initChart() {
  if (!chartRef.value) return
  chart = init(chartRef.value, null, { renderer: 'canvas' })
  updateChart()
}

function updateChart() {
  if (!chart) return

  const months = buildMonthGrid()
  const dataMap = {}
  if (!isEmpty.value) {
    if (Array.isArray(props.data)) {
      props.data.forEach(d => { dataMap[d[0]] = d[1] })
    } else {
      Object.entries(props.data).forEach(([date, count]) => { dataMap[date] = count })
    }
  }

  const yCategories = ['日', '一', '二', '三', '四', '五', '六']
  const scatterData = []
  const monthRanges = []
  let xIdx = 0

  months.forEach((m) => {
    const start = xIdx
    m.days.forEach((dayObj) => {
      if (dayObj === null) { xIdx++; return }
      const count = dataMap[dayObj.date] || 0
      const dow = new Date(m.year, m.month, dayObj.day).getDay()
      scatterData.push([xIdx, dow, count, dayObj.date])
      xIdx++
    })
    monthRanges.push({ label: m.label, start, end: xIdx - 1 })
    xIdx++
  })

  const maxVal = isEmpty.value ? 1 : Math.max(...Object.values(dataMap), 1)
  const totalX = xIdx
  const dark = isDark.value

  chart.setOption({
    tooltip: {
      show: !isEmpty.value,
      formatter: function (params) {
        const d = params.data
        return `<span style="color:#6b7280;font-size:11px">${d[3]}</span><br/><span style="color:#2563eb;font-weight:600;font-size:14px">${d[2]}</span> <span style="color:#6b7280;font-size:11px">篇</span>`
      },
      backgroundColor: dark ? 'rgba(17,24,39,0.95)' : 'rgba(255,255,255,0.96)',
      borderColor: dark ? '#374151' : '#e5e7eb',
      borderWidth: 1,
      textStyle: { color: dark ? '#f9fafb' : '#111827', fontSize: 12 },
      padding: [10, 14],
      extraCssText: 'border-radius:10px;box-shadow:0 4px 16px rgba(0,0,0,0.08);',
    },
    grid: { left: 30, right: 15, top: 22, bottom: 10, containLabel: false },
    xAxis: { type: 'category', data: Array.from({ length: totalX }, (_, i) => i), show: false },
    yAxis: {
      type: 'category', data: yCategories,
      axisLine: { show: false }, axisTick: { show: false },
      axisLabel: { color: dark ? '#6b7280' : '#9ca3af', fontSize: 9, fontFamily: 'DM Sans, sans-serif', margin: 6 },
      splitLine: { show: false },
    },
    series: [
      {
        type: 'custom',
        renderItem: function (params, api) {
          const x = api.value(0)
          const y = api.value(1)
          const count = api.value(2)
          const point = api.coord([x, y])
          const cellW = api.size([1, 0])[0] * 0.72
          const cellH = api.size([0, 1])[0] * 0.68

          let color
          if (isEmpty.value || count === 0) {
            color = dark ? '#1f2937' : '#f3f4f6'
          } else {
            const ratio = count / maxVal
            if (ratio < 0.2) color = dark ? '#1e3a5f' : '#dbeafe'
            else if (ratio < 0.4) color = dark ? '#1e40af' : '#93c5fd'
            else if (ratio < 0.65) color = dark ? '#2563eb' : '#60a5fa'
            else if (ratio < 0.85) color = dark ? '#3b82f6' : '#3b82f6'
            else color = dark ? '#60a5fa' : '#2563eb'
          }

          return {
            type: 'rect',
            shape: { x: point[0] - cellW / 2, y: point[1] - cellH / 2, width: cellW, height: cellH, r: 3 },
            style: { fill: color },
          }
        },
        data: scatterData,
        encode: { x: 0, y: 1 },
        animation: false,
      },
      ...monthRanges.map((mr) => ({
        type: 'custom',
        renderItem: function (params, api) {
          const midX = (mr.start + mr.end) / 2
          return {
            type: 'text',
            style: {
              text: mr.label,
              x: api.coord([midX, 0])[0],
              y: 10,
              fill: dark ? '#6b7280' : '#9ca3af',
              fontSize: 10,
              fontFamily: 'DM Sans, Noto Sans SC, sans-serif',
              align: 'center',
            },
          }
        },
        data: [{ value: [0, 0] }],
        silent: true,
        animation: false,
      })),
    ],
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

watch(() => props.data, updateChart, { deep: true })
watch(isDark, updateChart)
</script>

<template>
  <div class="relative">
    <div ref="chartRef" class="w-full h-[180px]" />
    <div v-if="isEmpty" class="absolute inset-0 flex items-center justify-center pointer-events-none">
      <p class="text-xs text-gray-400">暂无发布数据</p>
    </div>
  </div>
</template>
