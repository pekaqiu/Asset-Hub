<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="brand" style="margin-bottom: 24px">
        <span class="brand-mark">AD</span>
        <div>
          <div>后台管理</div>
          <small style="color: var(--color-muted)">管理员审核与统计</small>
        </div>
      </div>
      <RouterLink to="/admin">数据概览</RouterLink>
      <RouterLink to="/admin/users">用户管理</RouterLink>
      <RouterLink to="/admin/assets">素材审核</RouterLink>
      <RouterLink to="/admin/orders">订单管理</RouterLink>
      <RouterLink to="/admin/notices">公告管理</RouterLink>
      <RouterLink to="/">返回前台</RouterLink>
    </aside>
    <section class="admin-main">
      <div class="admin-topbar">
        <div>
          <h1 style="margin: 0">系统后台</h1>
          <p class="page-subtitle">审核、订单、公告与基础统计统一放在一个轻量管理端中。</p>
        </div>
      </div>
      <RouterView />
    </section>
  </div>
</template>

<script setup>
import { RouterLink, RouterView } from 'vue-router'
</script>

