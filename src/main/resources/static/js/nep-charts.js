/**
 * NEP Charts — ECharts 图表工具函数
 * 包含：中国地图热力图、统计图表初始化
 */
var NepCharts = (function() {
  'use strict';

  var chartInstances = {};

  /** 初始化一个 ECharts 实例并缓存 */
  function initChart(domId) {
    var dom = document.getElementById(domId);
    if (!dom) return null;
    if (chartInstances[domId]) {
      chartInstances[domId].dispose();
    }
    var chart = echarts.init(dom);
    chartInstances[domId] = chart;
    window.addEventListener('resize', function() { chart.resize(); });
    return chart;
  }

  /** 销毁所有缓存的图表实例 */
  function disposeAll() {
    Object.keys(chartInstances).forEach(function(key) {
      if (chartInstances[key]) chartInstances[key].dispose();
    });
    chartInstances = {};
  }

  /** 调整所有图表大小 */
  function resizeAll() {
    Object.keys(chartInstances).forEach(function(key) {
      if (chartInstances[key]) chartInstances[key].resize();
    });
  }

  /**
   * 渲染中国地图热力图
   * @param {string} domId - 容器 DOM ID
   * @param {Array} data - [{name: '北京', value: 120}, {name: '广东', value: 85}, ...]
   * @param {Object} options - 额外 ECharts 配置
   */
  function renderChinaHeatmap(domId, data, options) {
    var chart = initChart(domId);
    if (!chart) return;

    options = options || {};

    var baseOption = {
      tooltip: {
        trigger: 'item',
        formatter: function(params) {
          if (!params.value) return params.name + '<br/>暂无数据';
          return '<div class="heatmap-tooltip"><strong>' + params.name + '</strong><br/>'
            + 'AQI超标累计：<span style="color:#ef4444;font-weight:700">' + params.value + '</span> 次</div>';
        }
      },
      visualMap: {
        min: 0,
        max: options.visualMapMax || 200,
        left: 'left',
        bottom: '5%',
        text: ['高', '低'],
        inRange: {
          color: ['#e8f5e9', '#c8e6c9', '#fff176', '#ffb74d', '#ff8a65', '#e57373', '#d32f2f']
        },
        calculable: true,
        textStyle: { color: '#64748b', fontSize: 10 }
      },
      geo: {
        map: 'china',
        roam: false,
        zoom: 1.2,
        center: [104.5, 36],
        label: {
          show: true,
          fontSize: 8,
          color: '#64748b'
        },
        itemStyle: {
          areaColor: '#f5f5f5',
          borderColor: '#d0d0d0',
          borderWidth: 1
        },
        emphasis: {
          label: { fontSize: 12, color: '#1a202c' },
          itemStyle: { areaColor: '#e3f2fd' }
        }
      },
      series: [{
        name: 'AQI超标数量',
        type: 'map',
        map: 'china',
        geoIndex: 0,
        data: data,
        label: {
          show: true,
          fontSize: 8,
          color: '#64748b'
        },
        emphasis: {
          label: { fontSize: 12, color: '#1a202c' }
        }
      }]
    };

    chart.setOption(baseOption);

    // 如果地图未注册，则加载 GeoJSON
    if (!echarts.getMap('china')) {
      loadChinaMap(chart, data, options);
    }
  }

  /** 加载中国地图 GeoJSON 并重新渲染 */
  function loadChinaMap(chart, data, options) {
    // 从 CDN 加载中国地图
    fetch('https://geo.datav.aliyun.com/areas_v3/bound/100000_full.json')
      .then(function(resp) { return resp.json(); })
      .then(function(geoJson) {
        echarts.registerMap('china', geoJson);
        // 重新渲染
        if (chart && !chart.isDisposed()) {
          chart.setOption({
            geo: { map: 'china' },
            series: [{ map: 'china', data: data }]
          });
        }
      })
      .catch(function() {
        console.warn('无法加载中国地图GeoJSON，热力图将使用文本模式');
      });
  }

  /**
   * 渲染省分组柱状图 + AQI超标折线
   */
  function renderProvinceBar(domId, data) {
    var chart = initChart(domId);
    if (!chart) return;
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: {
        data: ['SO₂超标', 'CO超标', 'PM2.5超标', 'AQI超标'],
        textStyle: { color: '#64748b', fontSize: 10 },
        top: 0
      },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '36px', containLabel: true },
      xAxis: {
        type: 'category',
        data: data.map(function(d) { return d.province; }),
        axisLabel: { color: '#94a3b8', fontSize: 10 },
        axisTick: { show: false },
        axisLine: { lineStyle: { color: '#dcdfe6' } }
      },
      yAxis: {
        type: 'value',
        axisLabel: { color: '#94a3b8' },
        splitLine: { lineStyle: { color: '#f1f5f9' } }
      },
      series: [
        { name: 'SO₂超标', type: 'bar', data: data.map(function(d) { return d.so2Count || 0; }), itemStyle: { color: '#f87171', borderRadius: [3,3,0,0] }, barGap: '12%', barWidth: '16%' },
        { name: 'CO超标', type: 'bar', data: data.map(function(d) { return d.coCount || 0; }), itemStyle: { color: '#fbbf24', borderRadius: [3,3,0,0] }, barWidth: '16%' },
        { name: 'PM2.5超标', type: 'bar', data: data.map(function(d) { return d.pm25Count || 0; }), itemStyle: { color: '#a78bfa', borderRadius: [3,3,0,0] }, barWidth: '16%' },
        { name: 'AQI超标', type: 'line', data: data.map(function(d) { return d.aqiCount || 0; }), itemStyle: { color: '#0ea5e9' }, lineStyle: { width: 2.5 }, symbol: 'circle', symbolSize: 6, smooth: true }
      ]
    });
  }

  /**
   * 渲染AQI分布饼图
   */
  function renderDistPie(domId, data) {
    var chart = initChart(domId);
    if (!chart) return;
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['50%', '78%'],
        center: ['50%', '52%'],
        data: data.map(function(d) { return { value: d.count, name: d.level + '级' }; }),
        label: { color: '#94a3b8', fontSize: 9 }
      }],
      color: ['#22c55e', '#eab308', '#f97316', '#ef4444', '#a855f7']
    });
  }

  /**
   * 渲染AQI趋势折线图
   */
  function renderTrendLine(domId, data) {
    var chart = initChart(domId);
    if (!chart) return;
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '8px', containLabel: true },
      xAxis: {
        type: 'category',
        data: data.map(function(d) { return d.month; }),
        axisLabel: { color: '#94a3b8', fontSize: 10 },
        axisTick: { show: false },
        axisLine: { lineStyle: { color: '#dcdfe6' } }
      },
      yAxis: {
        type: 'value',
        axisLabel: { color: '#94a3b8' },
        splitLine: { lineStyle: { color: '#f1f5f9' } }
      },
      series: [{
        type: 'line',
        data: data.map(function(d) { return d.count; }),
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(41,128,185,0.18)' },
            { offset: 1, color: 'rgba(41,128,185,0)' }
          ])
        },
        itemStyle: { color: '#2980b9' },
        lineStyle: { width: 2.5, color: '#2980b9' }
      }]
    });
  }

  /**
   * 渲染覆盖率柱状图
   */
  function renderCoverageBar(domId, coverage) {
    var chart = initChart(domId);
    if (!chart) return;
    var pv = parseFloat(coverage.provinceCoverage) || 0;
    var cv = parseFloat(coverage.cityCoverage) || 0;
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '8%', right: '5%', bottom: '3%', top: '8px', containLabel: true },
      xAxis: {
        type: 'category',
        data: ['省覆盖率', '大城市覆盖率'],
        axisLabel: { color: '#64748b', fontSize: 11 },
        axisTick: { show: false },
        axisLine: { lineStyle: { color: '#dcdfe6' } }
      },
      yAxis: {
        type: 'value', max: 100,
        axisLabel: { color: '#94a3b8', formatter: '{value}%' },
        splitLine: { lineStyle: { color: '#f1f5f9' } }
      },
      series: [{
        type: 'bar',
        data: [pv, cv],
        barWidth: '40%',
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4ade80' },
            { offset: 1, color: '#22c55e' }
          ])
        },
        label: { show: true, position: 'top', formatter: '{c}%', color: '#64748b' }
      }]
    });
  }

  // Public API
  return {
    initChart: initChart,
    disposeAll: disposeAll,
    resizeAll: resizeAll,
    renderChinaHeatmap: renderChinaHeatmap,
    renderProvinceBar: renderProvinceBar,
    renderDistPie: renderDistPie,
    renderTrendLine: renderTrendLine,
    renderCoverageBar: renderCoverageBar
  };
})();
