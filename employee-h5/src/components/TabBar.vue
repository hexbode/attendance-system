<template>
  <!--
    全局底部导航（设计稿里的 Tabbar）
    用 van-tabbar 的 route 模式：切换时直接按 to 跳路由，
    并通过当前路由自动高亮，不需要手动维护 active 状态。
  -->
  <van-tabbar route active-color="#1989fa" inactive-color="#7d7e80" safe-area-inset-bottom>
    <van-tabbar-item replace to="/home" icon="clock-o">打卡</van-tabbar-item>
    <van-tabbar-item replace to="/records" icon="calendar-o">记录</van-tabbar-item>
    <van-tabbar-item replace to="/profile" icon="contact">我的</van-tabbar-item>
  </van-tabbar>
</template>

<script setup>
// 纯展示组件，无需额外逻辑
</script>

<style scoped>
/* Vant 的文字大小比设计稿略大，这里压回 10px 以贴合设计稿 */
:deep(.van-tabbar-item__text) {
  font-size: 10px;
  line-height: 14px;
}
</style>
