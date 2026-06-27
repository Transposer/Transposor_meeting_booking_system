/** Reservation status constants */
export const RESERVATION_STATUS = {
  PENDING: 0,
  APPROVED: 1,
  REJECTED: 2,
  CANCELLED: 3,
}

export const RESERVATION_STATUS_MAP = {
  [RESERVATION_STATUS.PENDING]: { text: '待审核', type: 'warning' },
  [RESERVATION_STATUS.APPROVED]: { text: '已通过', type: 'success' },
  [RESERVATION_STATUS.REJECTED]: { text: '已拒绝', type: 'danger' },
  [RESERVATION_STATUS.CANCELLED]: { text: '已取消', type: 'info' },
}

/** Room status */
export const ROOM_STATUS = {
  DISABLED: 0,
  ENABLED: 1,
}

export const ROOM_STATUS_MAP = {
  [ROOM_STATUS.DISABLED]: { text: '已禁用', type: 'danger' },
  [ROOM_STATUS.ENABLED]: { text: '已启用', type: 'success' },
}

/** User types */
export const USER_TYPE = {
  NORMAL: 0,
  ADMIN: 1,
}

export const USER_TYPE_MAP = {
  [USER_TYPE.NORMAL]: { text: '普通用户', type: 'primary' },
  [USER_TYPE.ADMIN]: { text: '管理员', type: 'danger' },
}

/** User status */
export const USER_STATUS = {
  DISABLED: 0,
  ENABLED: 1,
}

export const USER_STATUS_MAP = {
  [USER_STATUS.DISABLED]: { text: '已禁用', type: 'danger' },
  [USER_STATUS.ENABLED]: { text: '已启用', type: 'success' },
}

/** API base configuration */
export const API_CONFIG = {
  BASE_URL: '/api',
  TIMEOUT: 10000,
}

/** Pagination defaults */
export const PAGINATION = {
  DEFAULT_PAGE_SIZE: 10,
  PAGE_SIZES: [10, 20, 50, 100],
}
