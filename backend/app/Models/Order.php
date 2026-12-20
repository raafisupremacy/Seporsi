<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\Relations\HasOne;

class Order extends Model
{
    public const STATUSES = [
        'pending',
        'processing',
        'ready',
        'completed',
        'cancelled',
    ];

    public const ACTIVE_STATUSES = [
        'pending',
        'processing',
        'ready',
    ];

    /**
     * @var list<string>
     */
    protected $fillable = [
        'user_id',
        'customer_id',
        'order_date',
        'status',
        'total',
        'notes',
    ];

    /**
     * @return array<string, string>
     */
    protected function casts(): array
    {
        return [
            'total' => 'decimal:2',
            'order_date' => 'datetime',
        ];
    }

    public function items(): HasMany
    {
        return $this->hasMany(OrderDetail::class);
    }

    public function customer(): BelongsTo
    {
        return $this->belongsTo(Customer::class);
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function transaction(): HasOne
    {
        return $this->hasOne(Transaction::class);
    }

    public function canTransitionTo(string $status): bool
    {
        $allowed = match ($this->status) {
            'pending' => ['processing', 'cancelled'],
            'processing' => ['ready', 'cancelled'],
            default => [],
        };

        return in_array($status, $allowed, true);
    }
}
