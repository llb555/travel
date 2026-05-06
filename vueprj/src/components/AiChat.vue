<script setup>
import {
  computed,
  nextTick,
  onBeforeUnmount,
  reactive,
  ref,
  watch,
} from "vue";
import { ElMessage } from "element-plus";
import MarkdownIt from "markdown-it";
import request from "@/utils/request.js";

const md = new MarkdownIt({
  linkify: true,
  breaks: true,
});

const chatEl = ref(null);
let eventSource = null;
const isMobile = ref(false);

const props = defineProps({
  modelValue: { type: Boolean, default: undefined },
});
const emit = defineEmits(["update:modelValue"]);

const data = reactive({
  open: false,
  sessionId: (() => {
    const user = JSON.parse(localStorage.getItem("code_user") || "{}");
    return user?.id ? `user-${user.id}` : `guest-${Date.now()}`;
  })(),
  input: "",
  sending: false,
  messages: [
    {
      id: crypto?.randomUUID?.() ?? String(Math.random()),
      role: "assistant",
      content: "你好，我是 AI 助手。你可以直接问我系统怎么用，或遇到什么问题。",
      ts: Date.now(),
    },
  ],
});

const fab = reactive({
  x: null, // number | null
  y: null, // number | null
});
let fabDrag = null; // { startX, startY, originX, originY, moved }
const suppressFabClickUntil = ref(0);

const baseUrl = computed(() => {
  const url = request?.defaults?.baseURL || "";
  return url.endsWith("/") ? url.slice(0, -1) : url;
});

const currentUser = computed(() => {
  try {
    return JSON.parse(localStorage.getItem("code_user") || "{}");
  } catch {
    return {};
  }
});

const userAvatarSrc = computed(() => currentUser.value?.avatar || "");
const userAvatarFallbackText = computed(() =>
  (currentUser.value?.name || currentUser.value?.username || "我").toString().slice(0, 1)
);

const isControlled = computed(() => typeof props.modelValue === "boolean");
const open = computed({
  get: () => (isControlled.value ? props.modelValue : data.open),
  set: (v) => {
    if (isControlled.value) emit("update:modelValue", v);
    else data.open = v;
  },
});

function renderMarkdown(text) {
  const safe = (text ?? "").toString();
  return md.render(safe);
}

async function scrollToBottom() {
  await nextTick();
  const el = chatEl.value;
  if (!el) return;
  el.scrollTop = el.scrollHeight;
}

function stopStream() {
  if (eventSource) {
    eventSource.close();
    eventSource = null;
  }
  data.sending = false;
}

async function send() {
  const content = (data.input || "").trim();
  if (!content) return;
  if (!baseUrl.value) {
    ElMessage.error("未配置后端地址（request.baseURL 为空）");
    return;
  }
  if (data.sending) return;

  data.input = "";
  data.sending = true;

  const user = JSON.parse(localStorage.getItem("code_user") || "{}");
  const token = user?.token;

  const userMsg = {
    id: crypto?.randomUUID?.() ?? String(Math.random()),
    role: "user",
    content,
    ts: Date.now(),
  };
  data.messages.push(userMsg);

  const assistantMsg = {
    id: crypto?.randomUUID?.() ?? String(Math.random()),
    role: "assistant",
    content: "",
    ts: Date.now(),
  };
  data.messages.push(assistantMsg);
  await scrollToBottom();

  // SSE: /api/chat/stream?message=...&sessionId=...
  // 注意：EventSource 不能自定义请求头，所以 token 需要走 query 参数（后端 JWTInterceptor 支持 token 参数）
  const url =
    `${baseUrl.value}/api/chat/stream?message=${encodeURIComponent(content)}` +
    `&sessionId=${encodeURIComponent(data.sessionId)}` +
    (token ? `&token=${encodeURIComponent(token)}` : "");

  try {
    eventSource = new EventSource(url);

    eventSource.onmessage = (evt) => {
      assistantMsg.content += evt.data ?? "";
      scrollToBottom();
    };

    eventSource.onerror = () => {
      // 浏览器在服务端 close 时也可能触发 error；这里做一次兜底结束
      stopStream();
      if (!assistantMsg.content) {
        assistantMsg.content = "对话服务异常，请稍后再试。";
      }
    };
  } catch (e) {
    stopStream();
    ElMessage.error("建立对话连接失败");
  }
}

function clearChat() {
  stopStream();
  data.messages = [
    {
      id: crypto?.randomUUID?.() ?? String(Math.random()),
      role: "assistant",
      content: "已清空对话。你可以继续提问。",
      ts: Date.now(),
    },
  ];
}

onBeforeUnmount(() => stopStream());

watch(
  () => open.value,
  async (v) => {
    if (v) {
      await scrollToBottom();
    } else {
      stopStream();
    }
  }
);

function updateIsMobile() {
  isMobile.value = window.matchMedia("(max-width: 768px)").matches;
}

updateIsMobile();
window.addEventListener("resize", updateIsMobile);
onBeforeUnmount(() => window.removeEventListener("resize", updateIsMobile));

function clampFabPos(x, y) {
  const size = 48;
  const vw = window.innerWidth;
  const vh = window.innerHeight;
  const maxX = Math.max(0, vw - size);
  const maxY = Math.max(0, vh - size);
  return {
    x: Math.min(Math.max(0, x), maxX),
    y: Math.min(Math.max(0, y), maxY),
  };
}

function onFabPointerDown(e) {
  // 仅主按键/触摸
  if (e.pointerType === "mouse" && e.button !== 0) return;

  const size = 48;
  const defaultX = window.innerWidth - size - 18;
  const defaultY = window.innerHeight - size - 18;
  const originX = typeof fab.x === "number" ? fab.x : defaultX;
  const originY = typeof fab.y === "number" ? fab.y : defaultY;

  fabDrag = {
    startX: e.clientX,
    startY: e.clientY,
    originX,
    originY,
    moved: false,
  };

  e.currentTarget?.setPointerCapture?.(e.pointerId);
}

function onFabPointerMove(e) {
  if (!fabDrag) return;
  const dx = e.clientX - fabDrag.startX;
  const dy = e.clientY - fabDrag.startY;
  if (Math.abs(dx) + Math.abs(dy) > 4) fabDrag.moved = true;

  const p = clampFabPos(fabDrag.originX + dx, fabDrag.originY + dy);
  fab.x = p.x;
  fab.y = p.y;
}

function onFabPointerUp(e) {
  // 如果发生过拖动，则阻止这次 click 打开弹窗
  if (fabDrag?.moved) {
    suppressFabClickUntil.value = Date.now() + 500; // 屏蔽接下来一次 click
    e.preventDefault?.();
    e.stopPropagation?.();
  }
  fabDrag = null;
}

function onFabClick() {
  // 避免“拖动后松手触发 click”
  if (Date.now() < suppressFabClickUntil.value) return;
  open.value = true;
}
</script>

<template>
  <div>
    <button
      v-if="!open"
      class="floating-btn"
      type="button"
      :style="{
        left: fab.x == null ? null : `${fab.x}px`,
        top: fab.y == null ? null : `${fab.y}px`,
        right: fab.x == null ? '18px' : null,
        bottom: fab.y == null ? '18px' : null,
      }"
      @pointerdown="onFabPointerDown"
      @pointermove="onFabPointerMove"
      @pointerup="onFabPointerUp"
      @click="onFabClick"
    >
      AI
    </button>

    <el-dialog
      v-model="open"
      class="ai-chat-dialog"
      title="AI 对话助手"
      :width="isMobile ? '100%' : '360px'"
      :fullscreen="isMobile"
      :modal="false"
      :modal-penetrable="true"
      :lock-scroll="false"
      :trap-focus="false"
      draggable
      :destroy-on-close="false"
      :close-on-click-modal="false"
    >
      <div class="ai-chat">
        <div class="toolbar">
          <div class="title">
            <div class="dot" />
            <div class="text">AI 对话助手</div>
          </div>
          <div class="actions">
            <el-button size="small" @click="clearChat" :disabled="data.sending"
              >清空</el-button
            >
            <el-button
              size="small"
              type="danger"
              @click="stopStream"
              :disabled="!data.sending"
              >停止</el-button
            >
          </div>
        </div>

        <div ref="chatEl" class="messages">
          <div
            v-for="m in data.messages"
            :key="m.id"
            class="msg"
            :class="m.role === 'user' ? 'msg-user' : 'msg-ai'"
          >
            <div v-if="m.role !== 'user'" class="avatar">
              <el-avatar :size="32" class="ai-avatar">AI</el-avatar>
            </div>

            <div class="bubble">
              <div
                v-if="m.role === 'assistant'"
                class="content md"
                v-html="renderMarkdown(m.content || '')"
              />
              <div v-else class="content plain">{{ m.content }}</div>
            </div>

            <div v-if="m.role === 'user'" class="avatar">
              <el-avatar :size="32" :src="userAvatarSrc" class="user-avatar">
                {{ userAvatarFallbackText }}
              </el-avatar>
            </div>
          </div>
          <div v-if="data.sending" class="typing">
            <span class="typing-dot" />
            <span class="typing-dot" />
            <span class="typing-dot" />
          </div>
        </div>

        <div class="composer">
          <el-input
            v-model="data.input"
            type="textarea"
            :rows="2"
            resize="none"
            placeholder="输入问题，Enter 发送，Shift+Enter 换行"
            :disabled="data.sending"
            @keydown.enter.exact.prevent="send"
            @keydown.enter.shift.exact.stop
          />
          <el-button
            class="send-btn"
            type="primary"
            :loading="data.sending"
            @click="send"
          >
            发送
          </el-button>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="open = false" :disabled="data.sending"
            >关闭</el-button
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.ai-chat-dialog :deep(.el-dialog) {
  margin: 0;
  position: fixed;
  right: 18px;
  bottom: 88px;
  border-radius: 12px;
  overflow: hidden;
  /* 视觉 */
  border: 10px solid #0b2a6f;
  box-shadow:
    0 18px 50px rgba(17, 24, 39, 0.18),
    0 6px 18px rgba(17, 24, 39, 0.12);
}

.ai-chat-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.ai-chat-dialog :deep(.el-dialog__footer) {
  padding: 10px 14px;
  border-top: 1px solid #f2f3f5;
}

.ai-chat-dialog :deep(.el-dialog__header) {
  padding: 12px 14px;
  border-bottom: 1px solid #f2f3f5;
}

.ai-chat-dialog :deep(.el-dialog__headerbtn) {
  top: 12px;
}

.floating-btn {
  position: fixed;
  right: 18px;
  bottom: 18px;
  width: 48px;
  height: 48px;
  border-radius: 999px;
  border: 0;
  cursor: pointer;
  font-weight: 700;
  color: #fff;
  background: #4f46e5;
  touch-action: none;
  box-shadow:
    0 10px 25px rgba(79, 70, 229, 0.35),
    0 2px 6px rgba(17, 24, 39, 0.18);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}

.ai-chat {
  height: 460px;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 12px;
  border: 1px solid #ebeef5;
  overflow: hidden;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 14px;
  border-bottom: 1px solid #f2f3f5;
  background: linear-gradient(180deg, #fbfbff 0%, #ffffff 100%);
}

.title {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;

  .dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;
    background: #4f46e5;
    box-shadow: 0 0 0 4px rgba(79, 70, 229, 0.12);
  }
  .text {
    font-size: 16px;
    font-weight: 600;
    color: #111827;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.messages {
  flex: 1;
  padding: 14px;
  overflow: auto;
  background: #fafafa;
}

.msg {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin: 10px 0;
}

.avatar {
  flex: 0 0 auto;
}

.ai-avatar {
  background: #111827;
  color: #fff;
}

.user-avatar {
  background: #4f46e5;
  color: #fff;
}

.msg-user {
  justify-content: flex-end;

  .bubble {
    background: #4f46e5;
    color: #fff;
    border-top-right-radius: 6px;
  }
}

.msg-ai {
  justify-content: flex-start;

  .bubble {
    background: #ffffff;
    border: 1px solid #e6e8ee;
    color: #111827;
    border-top-left-radius: 6px;
  }
}

.bubble {
  max-width: min(760px, 92%);
  padding: 10px 12px;
  border-radius: 12px;
  line-height: 1.55;
  word-break: break-word;
}

.content.plain {
  white-space: pre-wrap;
}

.content.md :deep(p) {
  margin: 6px 0;
}
.content.md :deep(code) {
  padding: 2px 6px;
  border-radius: 6px;
  background: rgba(17, 24, 39, 0.06);
}
.content.md :deep(pre) {
  padding: 10px 12px;
  border-radius: 10px;
  background: rgba(17, 24, 39, 0.06);
  overflow: auto;
}

.typing {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 6px 0 2px;
  padding-left: 4px;
}
.typing-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #9ca3af;
  animation: blink 1.2s infinite ease-in-out;
}
.typing-dot:nth-child(2) {
  animation-delay: 0.15s;
}
.typing-dot:nth-child(3) {
  animation-delay: 0.3s;
}
@keyframes blink {
  0%,
  100% {
    opacity: 0.35;
  }
  50% {
    opacity: 1;
  }
}

.composer {
  padding: 12px 14px;
  border-top: 1px solid #f2f3f5;
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 10px;
  background: #fff;
}

.send-btn {
  height: 100%;
  min-width: 88px;
}

@media (max-width: 768px) {
  .ai-chat-dialog :deep(.el-dialog) {
    position: relative;
    right: auto;
    bottom: auto;
    border-radius: 0;
  }

  .ai-chat {
    border-radius: 10px;
    height: calc(100vh - 110px);
  }
  .messages {
    padding: 12px;
  }
  .composer {
    grid-template-columns: 1fr;
  }
  .send-btn {
    width: 100%;
    min-height: 40px;
  }
}
</style>