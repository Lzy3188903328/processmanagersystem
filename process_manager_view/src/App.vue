<template>
  <router-view v-slot="{ Component }">
    <transition name="fade-slide" mode="out-in">
      <component :is="Component" />
    </transition>
  </router-view>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
html, body, #app {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

/* ========== CSS Variables ========== */
:root {
  --primary: #2563eb;
  --primary-light: #3b82f6;
  --primary-dark: #1d4ed8;
  --success: #10b981;
  --warning: #f59e0b;
  --danger: #ef4444;
  --info: #3b82f6;
  --text-main: #1f2937;
  --text-secondary: #6b7280;
  --text-muted: #9ca3af;
  --bg-body: #f3f4f6;
  --bg-card: #ffffff;
  --border-color: #e5e7eb;
  --shadow-sm: 0 1px 2px 0 rgba(0,0,0,0.05);
  --shadow-md: 0 4px 6px -1px rgba(0,0,0,0.1), 0 2px 4px -2px rgba(0,0,0,0.1);
  --shadow-lg: 0 10px 15px -3px rgba(0,0,0,0.1), 0 4px 6px -4px rgba(0,0,0,0.1);
  --radius-sm: 6px;
  --radius-md: 10px;
  --radius-lg: 16px;
  --transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

/* ========== Global Element Overrides ========== */
body {
  color: var(--text-main);
  background: var(--bg-body);
}

/* Page titles - use .page-title class instead */
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-main);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  gap: 10px;
}
.page-title::before {
  content: '';
  width: 4px;
  height: 22px;
  background: linear-gradient(180deg, var(--primary), var(--primary-light));
  border-radius: 2px;
  display: inline-block;
}

/* Card enhancements */
.el-card {
  border-radius: var(--radius-md) !important;
  border: none !important;
  box-shadow: var(--shadow-md) !important;
  transition: var(--transition);
}
.el-card:hover {
  box-shadow: var(--shadow-lg) !important;
}
.el-card__header {
  border-bottom: 1px solid var(--border-color) !important;
  padding: 16px 20px !important;
  font-weight: 600;
  color: var(--text-main);
}

/* Table enhancements */
.el-table {
  border-radius: var(--radius-sm);
  overflow: hidden;
  font-size: 13px;
}
.el-table th.el-table__cell {
  background: #f9fafb !important;
  color: var(--text-main);
  font-weight: 600;
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: 0.3px;
  padding: 10px 0;
}
.el-table td.el-table__cell {
  font-size: 13px;
  color: var(--text-secondary);
  padding: 8px 0;
}
.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell {
  background: #fafafa;
}
.el-table .cell {
  line-height: 1.5;
}

/* Button enhancements */
.el-button {
  border-radius: var(--radius-sm) !important;
  transition: var(--transition);
  padding: 8px 15px;
  font-size: 13px;
}
/* 表格操作列按钮间距 */
.el-table .cell .el-button {
  margin-right: 4px !important;
  margin-left: 0 !important;
}
.el-table .cell .el-button:last-child {
  margin-right: 0 !important;
}
.el-table .cell .el-button--small {
  padding: 3px 8px !important;
  font-size: 12px !important;
  height: 26px !important;
}
.el-button--primary {
  background: linear-gradient(135deg, var(--primary), var(--primary-light)) !important;
  border: none !important;
  box-shadow: 0 2px 6px rgba(37, 99, 235, 0.3);
}
.el-button--primary:hover {
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
  transform: translateY(-1px);
}
.el-button--success {
  background: linear-gradient(135deg, #059669, #10b981) !important;
  border: none !important;
  box-shadow: 0 2px 6px rgba(16, 185, 129, 0.3);
}
.el-button--danger {
  background: linear-gradient(135deg, #dc2626, #ef4444) !important;
  border: none !important;
  box-shadow: 0 2px 6px rgba(239, 68, 68, 0.3);
}
.el-button--warning {
  background: linear-gradient(135deg, #d97706, #f59e0b) !important;
  border: none !important;
  box-shadow: 0 2px 6px rgba(245, 158, 11, 0.3);
}
.el-button--info {
  background: linear-gradient(135deg, #4b5563, #6b7280) !important;
  border: none !important;
}

/* Input enhancements */
.el-input__wrapper {
  border-radius: var(--radius-sm) !important;
  box-shadow: 0 0 0 1px var(--border-color) inset !important;
  transition: var(--transition);
  padding: 8px 12px;
  font-size: 15px;
}
.el-input__inner {
  font-size: 15px;
  height: 24px;
}
.el-input__wrapper.is-focus {
  box-shadow: 0 0 0 1px var(--primary) inset, 0 0 0 3px rgba(37,99,235,0.1) !important;
}

/* Select enhancements */
.el-select .el-input.is-focus .el-input__wrapper {
  box-shadow: 0 0 0 1px var(--primary) inset, 0 0 0 3px rgba(37,99,235,0.1) !important;
}

/* Tag enhancements */
.el-tag {
  border-radius: 999px !important;
  padding: 0 10px !important;
  font-weight: 500;
}

/* Dialog enhancements */
.el-dialog {
  border-radius: var(--radius-lg) !important;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1), 0 8px 10px -6px rgba(0,0,0,0.1) !important;
}
.el-dialog__header {
  padding: 20px 24px !important;
  border-bottom: 1px solid var(--border-color) !important;
}
.el-dialog__body {
  padding: 24px !important;
}
.el-dialog__footer {
  padding: 16px 24px !important;
  border-top: 1px solid var(--border-color) !important;
}

/* Pagination enhancements */
.el-pagination {
  margin-top: 20px !important;
}
.el-pagination .el-pager li.is-active {
  background: var(--primary) !important;
  color: #fff !important;
  border-radius: var(--radius-sm);
}

/* Menu enhancements */
.el-menu {
  border-right: none !important;
}

/* Dropdown enhancements */
.el-dropdown-menu {
  border-radius: var(--radius-md) !important;
  box-shadow: var(--shadow-lg) !important;
  border: 1px solid var(--border-color) !important;
  padding: 6px !important;
}
.el-dropdown-menu__item {
  border-radius: var(--radius-sm);
  padding: 8px 12px !important;
  font-size: 13px;
}
.el-dropdown-menu__item:hover {
  background: #f3f4f6 !important;
  color: var(--primary) !important;
}

/* Form enhancements */
.el-form-item__label {
  color: var(--text-secondary);
  font-weight: 500;
  font-size: 15px;
}
.el-form-item {
  margin-bottom: 22px;
}

/* Upload button fix */
.el-upload .el-button {
  margin-right: 0;
}

/* Scrollbar */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}
::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}

/* Animations */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Filter bar / Search area global style */
.filter-bar,
.search-bar {
  background: #f9fafb;
  padding: 16px;
  border-radius: var(--radius-md);
  margin-bottom: 20px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

/* Global responsive helpers */
@media (max-width: 768px) {
  .el-dialog {
    width: 90vw !important;
  }
  .filter-bar,
  .search-bar {
    flex-direction: column;
    align-items: stretch;
  }
  .filter-bar .el-input,
  .filter-bar .el-select,
  .search-bar .el-input,
  .search-bar .el-select {
    width: 100% !important;
  }
}
</style>
