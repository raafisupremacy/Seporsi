<?php

namespace App\Services;

use App\Models\Order;
use Carbon\CarbonImmutable;
use Carbon\CarbonInterface;
use Illuminate\Support\Facades\DB;

class SalesReportService
{
    /**
     * @return array<string, mixed>
     */
    public function build(string $period, CarbonImmutable $date): array
    {
        [$start, $end] = $this->resolveRange($period, $date);

        $completedOrders = Order::query()
            ->where('status', 'completed')
            ->whereBetween('order_date', [$start, $end])
            ->get(['id', 'order_date', 'total']);

        $totalRevenue = (int) round((float) $completedOrders->sum('total'));
        $ordersCompleted = $completedOrders->count();
        $ordersCancelled = Order::query()
            ->where('status', 'cancelled')
            ->whereBetween('order_date', [$start, $end])
            ->count();

        $topProducts = DB::table('order_details')
            ->join('orders', 'orders.id', '=', 'order_details.order_id')
            ->join('products', 'products.id', '=', 'order_details.product_id')
            ->where('orders.status', 'completed')
            ->whereBetween('orders.order_date', [$start, $end])
            ->selectRaw('order_details.product_id, products.name, SUM(order_details.quantity) as total_qty, SUM(order_details.subtotal) as total_revenue')
            ->groupBy('order_details.product_id', 'products.name')
            ->orderByDesc('total_qty')
            ->orderByDesc('total_revenue')
            ->limit(5)
            ->get()
            ->map(fn ($row): array => [
                'product_id' => (int) $row->product_id,
                'name' => (string) $row->name,
                'quantity' => (int) $row->total_qty,
                'revenue' => (int) round((float) $row->total_revenue),
            ])
            ->values()
            ->all();

        $paymentTotals = DB::table('transactions')
            ->join('orders', 'orders.id', '=', 'transactions.order_id')
            ->where('orders.status', 'completed')
            ->whereBetween('orders.order_date', [$start, $end])
            ->selectRaw('transactions.payment_method, SUM(orders.total) as revenue')
            ->groupBy('transactions.payment_method')
            ->pluck('revenue', 'payment_method');

        $byPaymentMethod = [
            'cash' => (int) round((float) ($paymentTotals['cash'] ?? 0)),
            'qris' => (int) round((float) ($paymentTotals['qris'] ?? 0)),
            'transfer' => (int) round((float) ($paymentTotals['transfer'] ?? 0)),
        ];

        $chart = $this->buildChart($period, $end, $completedOrders);

        return [
            'period' => $period,
            'start_date' => $start->toDateString(),
            'end_date' => $end->toDateString(),
            'total_revenue' => $totalRevenue,
            'orders_completed' => $ordersCompleted,
            'orders_cancelled' => $ordersCancelled,
            'top_products' => $topProducts,
            'by_payment_method' => $byPaymentMethod,
            'chart' => $chart,
        ];
    }

    /**
     * @return array{0: CarbonImmutable, 1: CarbonImmutable}
     */
    private function resolveRange(string $period, CarbonImmutable $date): array
    {
        return match ($period) {
            'weekly' => [
                $date->startOfWeek(CarbonInterface::MONDAY)->startOfDay(),
                $date->endOfWeek(CarbonInterface::SUNDAY)->endOfDay(),
            ],
            'monthly' => [
                $date->startOfMonth()->startOfDay(),
                $date->endOfMonth()->endOfDay(),
            ],
            default => [
                $date->startOfDay(),
                $date->endOfDay(),
            ],
        };
    }

    /**
     * @param  \Illuminate\Support\Collection<int, Order>  $completedOrders
     * @return list<array{label: string, revenue: int}>
     */
    private function buildChart(string $period, CarbonImmutable $end, $completedOrders): array
    {
        if ($period === 'daily') {
            $buckets = [];
            for ($hour = 8; $hour <= 21; $hour++) {
                $buckets[sprintf('%02d', $hour)] = 0;
            }

            foreach ($completedOrders as $order) {
                $hourKey = $order->order_date->timezone('Asia/Jakarta')->format('H');
                if (array_key_exists($hourKey, $buckets)) {
                    $buckets[$hourKey] += (int) round((float) $order->total);
                }
            }

            return $this->formatBuckets($buckets);
        }

        if ($period === 'weekly') {
            $dayLabels = [
                1 => 'Sen',
                2 => 'Sel',
                3 => 'Rab',
                4 => 'Kam',
                5 => 'Jum',
                6 => 'Sab',
                7 => 'Min',
            ];
            $buckets = array_fill_keys(array_values($dayLabels), 0);

            foreach ($completedOrders as $order) {
                $dayIndex = $order->order_date->timezone('Asia/Jakarta')->dayOfWeekIso;
                $label = $dayLabels[$dayIndex];
                $buckets[$label] += (int) round((float) $order->total);
            }

            return $this->formatBuckets($buckets);
        }

        $buckets = [];
        for ($day = 1; $day <= $end->day; $day++) {
            $buckets[(string) $day] = 0;
        }

        foreach ($completedOrders as $order) {
            $dayKey = (string) $order->order_date->timezone('Asia/Jakarta')->day;
            if (array_key_exists($dayKey, $buckets)) {
                $buckets[$dayKey] += (int) round((float) $order->total);
            }
        }

        return $this->formatBuckets($buckets);
    }

    /**
     * @param  array<string, int>  $buckets
     * @return list<array{label: string, revenue: int}>
     */
    private function formatBuckets(array $buckets): array
    {
        $chart = [];
        foreach ($buckets as $label => $revenue) {
            $chart[] = [
                'label' => (string) $label,
                'revenue' => $revenue,
            ];
        }

        return $chart;
    }
}
