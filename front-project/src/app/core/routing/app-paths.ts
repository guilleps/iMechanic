/**
 * Rutas de la app en un solo lugar. Los segmentos siguen las áreas del backend:
 * /auth, /workshop (administrador y atención), /mechanic y /customer.
 * Los enlaces de los correos apuntan a /auth/confirm, /auth/activate, /auth/reset-password
 * y /customer/orders/:id; no cambiarlos sin cambiar el backend.
 */
export const URLS = {
  home: '/',
  login: '/auth/login',
  registerWorkshop: '/auth/register/workshop',
  registerCustomer: '/auth/register/customer',
  forgotPassword: '/auth/forgot-password',
  resendConfirmation: '/auth/resend-confirmation',

  workshop: {
    dashboard: '/workshop/dashboard',
    board: '/workshop/orders',
    orderHistory: '/workshop/orders/history',
    newOrder: '/workshop/orders/new',
    order: (id: number) => `/workshop/orders/${id}`,
    customers: '/workshop/customers',
    newCustomer: '/workshop/customers/new',
    customer: (id: number) => `/workshop/customers/${id}`,
    vehicles: '/workshop/vehicles',
    vehicle: (id: number) => `/workshop/vehicles/${id}`,
    services: '/workshop/catalog',
    newService: '/workshop/catalog/new',
    service: (id: number) => `/workshop/catalog/${id}`,
    templates: '/workshop/catalog/templates',
    staff: '/workshop/staff',
    staffMember: (id: number) => `/workshop/staff/${id}`,
    settings: '/workshop/settings',
  },

  mechanic: {
    tasks: '/mechanic/tasks',
    history: '/mechanic/tasks/history',
    task: (id: number) => `/mechanic/tasks/${id}`,
    profile: '/mechanic/profile',
  },

  customer: {
    orders: '/customer/orders',
    order: (id: number) => `/customer/orders/${id}`,
    vehicles: '/customer/vehicles',
    profile: '/customer/profile',
  },
} as const;
