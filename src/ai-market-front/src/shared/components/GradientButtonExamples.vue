<template>
  <div class="button-examples">
    <div class="example-section">
      <h2>渐变按钮 - GradientButton</h2>
      <p class="description">丰富的渐变配色方案，支持流星、光芒、微光等特效</p>

      <!-- 各种配色 -->
      <div class="showcase-group">
        <h3>配色方案 / Color Schemes</h3>
        <div class="button-group">
          <GradientButton type="sunset">日落 Sunset</GradientButton>
          <GradientButton type="ocean">海洋 Ocean</GradientButton>
          <GradientButton type="forest">森林 Forest</GradientButton>
          <GradientButton type="aurora">极光 Aurora</GradientButton>
          <GradientButton type="galaxy">星系 Galaxy</GradientButton>
          <GradientButton type="fire">火焰 Fire</GradientButton>
          <GradientButton type="rose">玫瑰 Rose</GradientButton>
          <GradientButton type="lavender">薰衣草 Lavender</GradientButton>
          <GradientButton type="neon">霓虹 Neon</GradientButton>
          <GradientButton type="golden">金色 Golden</GradientButton>
        </div>
      </div>

      <!-- 特效变体 -->
      <div class="showcase-group">
        <h3>特效变体 / Effect Variants</h3>
        <div class="button-group">
          <GradientButton type="aurora" variant="solid">默认 Solid</GradientButton>
          <GradientButton type="ocean" variant="glow">光芒 Glow</GradientButton>
          <GradientButton type="fire" variant="meteor">流星 Meteor</GradientButton>
          <GradientButton type="forest" variant="shimmer">微光 Shimmer</GradientButton>
          <GradientButton type="sunset" variant="outline">轮廓 Outline</GradientButton>
        </div>
      </div>

      <!-- 尺寸 -->
      <div class="showcase-group">
        <h3>按钮尺寸 / Sizes</h3>
        <div class="button-group">
          <GradientButton type="aurora" size="small">小型 Small</GradientButton>
          <GradientButton type="ocean" size="medium">中型 Medium</GradientButton>
          <GradientButton type="forest" size="large">大型 Large</GradientButton>
          <GradientButton type="sunset" size="xlarge">超大 XLarge</GradientButton>
        </div>
      </div>

      <!-- 形状 -->
      <div class="showcase-group">
        <h3>按钮形状 / Shapes</h3>
        <div class="button-group">
          <GradientButton type="aurora" size="medium">默认圆角</GradientButton>
          <GradientButton type="ocean" size="medium" pill>胶囊 Pill</GradientButton>
          <GradientButton type="forest" size="medium" round>完全圆角 Round</GradientButton>
        </div>
      </div>

      <!-- 带图标 -->
      <div class="showcase-group">
        <h3>带图标 / With Icons</h3>
        <div class="button-group">
          <GradientButton type="aurora" :prefix-icon="StarIcon">
            收藏
          </GradientButton>
          <GradientButton type="ocean" :suffix-icon="ArrowIcon">
            继续阅读
          </GradientButton>
          <GradientButton type="fire" :prefix-icon="HeartIcon" :suffix-icon="ArrowIcon">
            点赞关注
          </GradientButton>
        </div>
      </div>

      <!-- 加载状态 -->
      <div class="showcase-group">
        <h3>状态 / States</h3>
        <div class="button-group">
          <GradientButton type="aurora">正常 Normal</GradientButton>
          <GradientButton type="ocean" loading>加载中 Loading</GradientButton>
          <GradientButton type="forest" disabled>禁用 Disabled</GradientButton>
        </div>
      </div>

      <!-- 全宽按钮 -->
      <div class="showcase-group">
        <h3>全宽按钮 / Full Width</h3>
        <div class="button-group block">
          <GradientButton type="sunset" variant="meteor" block>
            流星效果 - 全宽按钮
          </GradientButton>
          <GradientButton type="aurora" variant="glow" block>
            光芒效果 - 全宽按钮
          </GradientButton>
        </div>
      </div>

      <!-- 自定义渐变 -->
      <div class="showcase-group">
        <h3>自定义渐变 / Custom Gradient</h3>
        <div class="button-group">
          <GradientButton
            :custom-gradient="'linear-gradient(90deg, #ff00cc 0%, #3333ff 100%)'"
            variant="glow"
          >
            自定义配色
          </GradientButton>
          <GradientButton
            :custom-gradient="'linear-gradient(135deg, #ff6a00 0%, #ee0979 100%)'"
            variant="meteor"
          >
            火焰橙红
          </GradientButton>
        </div>
      </div>

      <!-- 代码示例 -->
      <div class="code-section">
        <h3>使用示例 / Usage</h3>
        <pre><code>&lt;!-- 基础用法 --&gt;
&lt;GradientButton type="aurora"&gt;极光按钮&lt;/GradientButton&gt;

&lt;!-- 带特效 --&gt;
&lt;GradientButton type="sunset" variant="meteor"&gt;流星按钮&lt;/GradientButton&gt;

&lt;!-- 带图标 --&gt;
&lt;GradientButton type="ocean" :prefix-icon="MyIcon" @click="handleClick"&gt;
  点击我
&lt;/GradientButton&gt;

&lt;!-- 加载状态 --&gt;
&lt;GradientButton type="fire" :loading="isLoading" block&gt;
  提交
&lt;/GradientButton&gt;

&lt;!-- 自定义渐变 --&gt;
&lt;GradientButton
  :custom-gradient="'linear-gradient(90deg, #ff00cc 0%, #3333ff 100%)'"
  variant="glow"
  size="large"
&gt;
  自定义渐变
&lt;/GradientButton&gt;</code></pre>
      </div>

      <!-- Props 表格 -->
      <div class="props-section">
        <h3>Props 参数</h3>
        <table>
          <thead>
            <tr>
              <th>属性</th>
              <th>类型</th>
              <th>默认值</th>
              <th>说明</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>type</td>
              <td>'sunset' | 'ocean' | 'forest' | 'aurora' | 'galaxy' | 'fire' | 'rose' | 'lavender' | 'shimmer' | 'neon' | 'golden'</td>
              <td>'aurora'</td>
              <td>渐变配色方案</td>
            </tr>
            <tr>
              <td>variant</td>
              <td>'solid' | 'outline' | 'glow' | 'meteor' | 'shimmer'</td>
              <td>'solid'</td>
              <td>按钮特效变体</td>
            </tr>
            <tr>
              <td>size</td>
              <td>'small' | 'medium' | 'large' | 'xlarge'</td>
              <td>'medium'</td>
              <td>按钮尺寸</td>
            </tr>
            <tr>
              <td>disabled</td>
              <td>boolean</td>
              <td>false</td>
              <td>是否禁用</td>
            </tr>
            <tr>
              <td>loading</td>
              <td>boolean</td>
              <td>false</td>
              <td>是否加载中</td>
            </tr>
            <tr>
              <td>block</td>
              <td>boolean</td>
              <td>false</td>
              <td>是否全宽</td>
            </tr>
            <tr>
              <td>pill</td>
              <td>boolean</td>
              <td>false</td>
              <td>是否胶囊形状</td>
            </tr>
            <tr>
              <td>round</td>
              <td>boolean</td>
              <td>false</td>
              <td>是否完全圆角</td>
            </tr>
            <tr>
              <td>prefixIcon</td>
              <td>Component</td>
              <td>-</td>
              <td>前缀图标</td>
            </tr>
            <tr>
              <td>suffixIcon</td>
              <td>Component</td>
              <td>-</td>
              <td>后缀图标</td>
            </tr>
            <tr>
              <td>customGradient</td>
              <td>string</td>
              <td>-</td>
              <td>自定义渐变 CSS</td>
            </tr>
            <tr>
              <td>glowColor</td>
              <td>string</td>
              <td>-</td>
              <td>光芒颜色</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { h } from 'vue'
import { GradientButton } from '@/shared/components'

// 图标示例
const StarIcon = () => h('svg', { width: 16, height: 16, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const ArrowIcon = () => h('svg', { width: 16, height: 16, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('polyline', { points: '9 18 15 12 9 6' })
])

const HeartIcon = () => h('svg', { width: 16, height: 16, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z' })
])
</script>

<style scoped>
.button-examples {
  min-height: 100vh;
  background: #0a0a0a;
  color: #fff;
  padding: 40px;
}

.example-section {
  max-width: 1200px;
  margin: 0 auto;
}

.example-section h2 {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.description {
  font-size: 14px;
  color: #999;
  margin-bottom: 40px;
}

.showcase-group {
  margin-bottom: 40px;
}

.showcase-group h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.button-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.button-group.block {
  flex-direction: column;
  align-items: stretch;
}

.code-section {
  margin-top: 40px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
}

.code-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 16px 0;
}

.code-section pre {
  margin: 0;
  overflow-x: auto;
}

.code-section code {
  font-family: 'Fira Code', 'Consolas', monospace;
  font-size: 13px;
  line-height: 1.6;
  color: #e5e5e5;
}

.props-section {
  margin-top: 40px;
}

.props-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 16px;
}

.props-section table {
  width: 100%;
  border-collapse: collapse;
  background: rgba(255, 255, 255, 0.02);
  border-radius: 12px;
  overflow: hidden;
}

.props-section th,
.props-section td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  font-size: 13px;
}

.props-section th {
  background: rgba(255, 255, 255, 0.05);
  font-weight: 600;
  color: #fff;
}

.props-section td {
  color: #ccc;
}

.props-section tr:last-child td {
  border-bottom: none;
}

.props-section code {
  font-family: 'Fira Code', 'Consolas', monospace;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.1);
  padding: 2px 6px;
  border-radius: 4px;
  color: #667eea;
}
</style>
