<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'
import {useLoginUserStore} from "@/stores/loginUser.ts";

const LoginUserStore = useLoginUserStore();
LoginUserStore.fetchLoginUser();
</script>

<template>
  <BasicLayout />
</template>

<style>
/* Global reset — keep minimal; component styles live in their own scoped blocks */
</style>
