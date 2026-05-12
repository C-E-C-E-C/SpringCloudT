<script setup lang="ts">
import { onLaunch, onShow, onHide } from "@dcloudio/uni-app";

onLaunch(() => {
  console.log("App Launch");
});
onShow(() => {
  console.log("App Show");
});
onHide(() => {
  console.log("App Hide");
});
</script>
<style lang="scss">
@import "uview-plus/index.scss";

/* 与 mall-frontend/src/styles.css 一致的页面底色与字体 */
page {
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
  background-color: var(--mall-bg, #fffef8);
  color: var(--mall-text, #4a4a4a);
  box-sizing: border-box;
}
</style>
