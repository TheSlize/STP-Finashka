package ru.circus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "performances")
public class Performance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int seats;

    @Column(name = "age_limit", nullable = false)
    private int ageLimit;

    @Formula("(seats - (select coalesce(sum(b.seats), 0) from bookings b"
            + " where b.performance_id = id and b.status <> 'CANCELLED'))")
    private int freeSeats;

    @ManyToMany
    @JoinTable(name = "performance_acts",
            joinColumns = @JoinColumn(name = "performance_id"),
            inverseJoinColumns = @JoinColumn(name = "act_id"))
    @OrderBy("title")
    private Set<Act> acts = new LinkedHashSet<>();

    public Performance() {
    }

    public Performance(String title, LocalDateTime startsAt, BigDecimal price, int seats, int ageLimit, Set<Act> acts) {
        this.title = title;
        this.startsAt = startsAt;
        this.price = price;
        this.seats = seats;
        this.ageLimit = ageLimit;
        this.acts = acts;
    }

    public int getDuration() {
        return acts.stream().mapToInt(Act::getDuration).sum();
    }

    public LocalDateTime getEndsAt() {
        return startsAt.plusMinutes(getDuration());
    }

    public boolean isStarted() {
        return !startsAt.isAfter(LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public int getAgeLimit() {
        return ageLimit;
    }

    public void setAgeLimit(int ageLimit) {
        this.ageLimit = ageLimit;
    }

    public int getFreeSeats() {
        return freeSeats;
    }

    public Set<Act> getActs() {
        return acts;
    }

    public void setActs(Set<Act> acts) {
        this.acts = acts;
    }
}
