<template>
  <span class="category-icon" :style="style">
    <component :is="iconComponent" />
  </span>
</template>

<script setup>
import { computed } from 'vue'
import {
  IdCard,
  Laptop,
  BookOpen,
  KeyRound,
  WalletCards,
  Umbrella,
  Shirt,
  Dumbbell,
  Package,
  Headphones,
  Smartphone,
  Glasses,
  Backpack,
  Briefcase,
  CreditCard,
  Bike,
  ShoppingBag,
  CircleEllipsis
} from 'lucide-vue-next'

const props = defineProps({
  icon: { type: String, default: 'Package' },
  color: { type: String, default: '#7568E8' },
  size: { type: Number, default: 42 }
})

const iconMap = {
  IdCard,
  Laptop,
  BookOpen,
  KeyRound,
  WalletCards,
  Umbrella,
  Shirt,
  Dumbbell,
  Package,
  Headphones,
  Smartphone,
  Glasses,
  Backpack,
  Briefcase,
  CreditCard,
  Bike,
  ShoppingBag,
  CircleEllipsis
}

const iconComponent = computed(() => iconMap[props.icon] || Package)

function hexToRgba(hex, alpha) {
  const safe = /^#?[0-9a-fA-F]{6}$/.test(hex || '') ? hex.replace('#', '') : '7568E8'
  const number = Number.parseInt(safe, 16)
  const r = (number >> 16) & 255
  const g = (number >> 8) & 255
  const b = number & 255
  return `rgba(${r}, ${g}, ${b}, ${alpha})`
}

const style = computed(() => ({
  '--cat-color': props.color,
  '--cat-soft': hexToRgba(props.color, 0.12),
  '--cat-glyph': `${Math.max(12, Math.round(props.size * 0.46))}px`,
  width: `${props.size}px`,
  height: `${props.size}px`,
  borderRadius: `${Math.round(props.size * 0.32)}px`
}))
</script>
