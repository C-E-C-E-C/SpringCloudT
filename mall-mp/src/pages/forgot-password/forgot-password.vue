<template>
  <view class="page">
    <view class="card form">
      <text class="title">找回密码</text>
      <text class="hint">向注册邮箱发送验证码，验证通过后设置新密码。</text>
      <up-form label-position="top" label-width="100%">
        <up-form-item label="注册邮箱">
          <up-input v-model="email" border="surround" placeholder="请输入注册时使用的邮箱" />
        </up-form-item>
        <up-form-item label="验证码" :border-bottom="false">
          <view class="code-row">
            <view class="code-input-wrap">
              <up-input
                v-model="code"
                border="surround"
                placeholder="6 位数字"
                :maxlength="6"
              />
            </view>
            <view class="code-btn-wrap">
              <up-button
                :text="sendBtnText"
                type="primary"
                shape="circle"
                plain
                size="small"
                :disabled="cooldown > 0"
                @click="onSendCode"
              />
            </view>
          </view>
        </up-form-item>
        <up-form-item label="新密码">
          <up-input v-model="newPassword" type="password" border="surround" placeholder="6-20 位字符" />
        </up-form-item>
        <up-form-item label="确认新密码">
          <up-input v-model="confirmPassword" type="password" border="surround" placeholder="再次输入新密码" />
        </up-form-item>
      </up-form>
      <up-button type="primary" shape="circle" text="重置密码" :loading="loading" @click="submit" />
      <view class="links">
        <text class="link" @click="goLogin">返回登录</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, onUnmounted, ref } from "vue";
import { resetPassword, sendEmailCode } from "@/services/auth.service";

const email = ref("");
const code = ref("");
const newPassword = ref("");
const confirmPassword = ref("");
const loading = ref(false);
const cooldown = ref(0);
let timer: ReturnType<typeof setInterval> | null = null;

const sendBtnText = computed(() => (cooldown.value > 0 ? `${cooldown.value}s 后重发` : "发送验证码"));

function clearTimer() {
  if (timer != null) {
    clearInterval(timer);
    timer = null;
  }
}

function startCooldown(seconds: number) {
  clearTimer();
  cooldown.value = seconds;
  timer = setInterval(() => {
    cooldown.value -= 1;
    if (cooldown.value <= 0) {
      clearTimer();
      cooldown.value = 0;
    }
  }, 1000);
}

onUnmounted(() => {
  clearTimer();
});

async function onSendCode() {
  if (!email.value.trim()) {
    uni.showToast({ title: "请填写邮箱", icon: "none" });
    return;
  }
  try {
    await sendEmailCode(email.value.trim());
    uni.showToast({ title: "验证码已发送", icon: "none" });
    startCooldown(60);
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "发送失败", icon: "none" });
  }
}

async function submit() {
  const em = email.value.trim();
  const c = code.value.trim();
  const p1 = newPassword.value;
  const p2 = confirmPassword.value;
  if (!em || !c || !p1 || !p2) {
    uni.showToast({ title: "请填写完整", icon: "none" });
    return;
  }
  if (p1.length < 6 || p1.length > 20) {
    uni.showToast({ title: "密码长度为 6-20 位", icon: "none" });
    return;
  }
  if (p1 !== p2) {
    uni.showToast({ title: "两次密码不一致", icon: "none" });
    return;
  }
  loading.value = true;
  try {
    await resetPassword({ email: em, code: c, newPassword: p1 });
    uni.showToast({ title: "密码已重置，请登录", icon: "success" });
    setTimeout(() => {
      uni.redirectTo({ url: "/pages/login/login" });
    }, 500);
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "重置失败", icon: "none" });
  } finally {
    loading.value = false;
  }
}

function goLogin() {
  uni.navigateBack({ fail: () => uni.redirectTo({ url: "/pages/login/login" }) });
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding: 32rpx 24rpx;
  box-sizing: border-box;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
  padding: 40rpx 32rpx;
}
.title {
  font-size: 40rpx;
  font-weight: 800;
  color: #ffb6c1;
  margin-bottom: 16rpx;
  display: block;
}
.hint {
  font-size: 26rpx;
  color: #888;
  line-height: 1.5;
  margin-bottom: 28rpx;
  display: block;
}
.code-row {
  display: flex;
  flex-direction: row;
  align-items: stretch;
  width: 100%;
  box-sizing: border-box;
}
/* 输入区吃掉剩余宽度；小程序 flex 子项须 min-width:0，否则会挤成一条竖线 */
.code-input-wrap {
  flex: 1;
  min-width: 0;
  margin-right: 16rpx;
}
.code-btn-wrap {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  margin-left: 20rpx;
}
/* 让 uview 根节点铺满容器，避免被同行按钮挤成竖条 */
.code-input-wrap :deep(.u-input) {
  width: 100%;
}
.links {
  margin-top: 28rpx;
  display: flex;
  justify-content: center;
}
.link {
  font-size: 28rpx;
  color: #ffb6c1;
}
</style>
