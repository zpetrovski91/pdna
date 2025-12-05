// Admin console side menu configuration
const consoleSideMenuItems = ['svarog_users', 'svarog_user_groups', 'currency', 'location']
const consoleSideMenuLabels = ['users', 'user_groups', 'currency_history', 'location']
const consoleSideMenuClickActions = ['users', 'groups', 'currency', 'location']

export const getConsoleSideMenuItems = () => {
  return { items: consoleSideMenuItems, labels: consoleSideMenuLabels, actions: consoleSideMenuClickActions }
}
