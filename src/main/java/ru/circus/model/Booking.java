package ru.circus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "visitor_id")
    private AppUser visitor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performance_id")
    private Performance performance;

    @Column(nullable = false)
    private int seats;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.NEW;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    protected Booking() {
    }

    public Booking(AppUser visitor, Performance performance, int seats, LocalDateTime createdAt) {
        this.visitor = visitor;
        this.performance = performance;
        this.seats = seats;
        this.total = performance.getPrice().multiply(BigDecimal.valueOf(seats));
        this.createdAt = createdAt;
    }

    public void pay(LocalDateTime time) {
        status = BookingStatus.PAID;
        paidAt = time;
    }

    public void cancel() {
        status = BookingStatus.CANCELLED;
    }

    public Long getId() {
        return id;
    }

    public AppUser getVisitor() {
        return visitor;
    }

    public Performance getPerformance() {
        return performance;
    }

    public int getSeats() {
        return seats;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
