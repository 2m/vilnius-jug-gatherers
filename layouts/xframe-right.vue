<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  url: string
  scale?: number
}>()

const scaleInvertPercent = computed(() => `${(1 / (props.scale || 1)) * 100}%`)
</script>

<template>
  <div class="grid grid-cols-4 w-full h-full">
    <div class="slidev-layout default" v-bind="$attrs">
      <slot />
    </div>
    <div relative class="col-span-3" :style="{ width: scaleInvertPercent, height: scaleInvertPercent }">
      <iframe
        is="x-frame-bypass"
        id="frame" class="w-full h-full"
        :src="url"
        :style="scale ? { transform: `scale(${scale})`, transformOrigin: 'top left' } : {}"
      />
    </div>
  </div>
</template>
