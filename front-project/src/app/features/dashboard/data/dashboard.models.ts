import { MechanicOption, OrderSummary } from '../../order/data/order.models';

export interface Dashboard {
  openOrders: number;
  inProgressOrders: number;
  readyOrders: number;
  vehiclesInWorkshop: number;
  deliveredToday: number;
  revenueToday: number;
  deliveredThisMonth: number;
  revenueThisMonth: number;
  customers: number;
  mechanics: MechanicOption[];
  recentOrders: OrderSummary[];
}
