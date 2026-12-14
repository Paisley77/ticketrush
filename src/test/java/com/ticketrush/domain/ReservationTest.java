package com.ticketrush.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.Duration;
import java.time.ZoneOffset;

class ReservationTest {
    /*
     * Time fields
     */
    private static final String fixedNow = "2026-01-01T00:00:00Z";
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse(fixedNow), ZoneOffset.UTC);
    private static final Duration FIXED_DURATION = Duration.ofMinutes(10);
    private static final Instant CREATED_AT = Instant.now(FIXED_CLOCK);
    private static final Instant EXPIRES_AT = CREATED_AT.plus(FIXED_DURATION);

    /*
     * Helpers
     */
    ReservationRequest makeRequest() {
        return new ReservationRequest(
                EventId.random(),
                CustomerId.random(),
                new TicketQuantity(20));
    }

    Reservation makeReservation() {
        return new Reservation(
                ReservationId.random(),
                makeRequest(),
                FIXED_CLOCK,
                FIXED_DURATION);
    }

    /*
     * Constructor validates arguments correctly
     */

    @Test
    void constructorRejectsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new Reservation(null, makeRequest(), FIXED_CLOCK, FIXED_DURATION));

        assertThrows(
                NullPointerException.class,
                () -> new Reservation(ReservationId.random(), null, FIXED_CLOCK, FIXED_DURATION));

        assertThrows(
                NullPointerException.class,
                () -> new Reservation(ReservationId.random(), makeRequest(), null, FIXED_DURATION));

        assertThrows(
                NullPointerException.class,
                () -> new Reservation(ReservationId.random(), makeRequest(), FIXED_CLOCK, null));
    }

    @Test
    void constructorRejectsZeroDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Reservation(ReservationId.random(), makeRequest(), FIXED_CLOCK, Duration.ZERO));
    }

    @Test
    void constructorRejectsNegativeDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Reservation(ReservationId.random(), makeRequest(), FIXED_CLOCK, FIXED_DURATION.negated()));
    }

    @ParameterizedTest
    @ValueSource(longs = { 0, -1, -10, -100 })
    void constructorRejectsInvalidDuration(long minutes) {
        Duration duration = Duration.ofMinutes(minutes);
        assertThrows(
                IllegalArgumentException.class,
                () -> new Reservation(ReservationId.random(), makeRequest(), FIXED_CLOCK, duration));
    }

    /*
     * Correct initialization
     */
    @Test
    void reservationStartsHeld() {
        Reservation reservation = makeReservation();
        assertEquals(ReservationStatus.HELD, reservation.getStatus());
    }

    @Test
    void reservationExpiresAtCorrect() {
        Reservation reservation = makeReservation();
        assertEquals(EXPIRES_AT, reservation.getExpiresAt());
    }

    /*
     * TRANSITION MODELS: VALIDATE TIMING
     */

    @Test
    void confirmBeforeExpirationAccepted() {
        Reservation reservation = makeReservation();
        assertDoesNotThrow(() -> reservation.confirm(FIXED_CLOCK));
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
    }

    @Test
    void confirmAtExpirationRejected() {
        Reservation reservation = makeReservation();
        assertThrows(
                IllegalStateException.class,
                () -> reservation.confirm(Clock.offset(FIXED_CLOCK, FIXED_DURATION)));
        assertEquals(ReservationStatus.HELD, reservation.getStatus());
    }

    @Test
    void confirmAfterExpirationRejected() {
        Reservation reservation = makeReservation();
        assertThrows(
                IllegalStateException.class,
                () -> reservation.confirm(Clock.fixed(EXPIRES_AT.plusNanos(1), FIXED_CLOCK.getZone())));
        assertEquals(ReservationStatus.HELD, reservation.getStatus());
    }

    @Test
    void cancelFromHeldAccepted() {
        Reservation reservation = makeReservation();
        assertDoesNotThrow(
                () -> reservation.cancel());
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    void expireAtDeadlineAccepted() {
        Reservation reservation = makeReservation();
        assertDoesNotThrow(
                () -> reservation.expire(Clock.offset(FIXED_CLOCK, FIXED_DURATION)));
        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
    }

    @Test
    void expireAfterDeadlineAccepted() {
        Reservation reservation = makeReservation();
        assertDoesNotThrow(
                () -> reservation.expire(Clock.fixed(EXPIRES_AT.plusNanos(1), FIXED_CLOCK.getZone())));
        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
    }

    @Test
    void expireBeforeDeadlineRejected() {
        Reservation reservation = makeReservation();
        assertThrows(
                IllegalStateException.class,
                () -> reservation.expire(Clock.fixed(EXPIRES_AT.minusNanos(1), FIXED_CLOCK.getZone())));
        assertEquals(ReservationStatus.HELD, reservation.getStatus());
    }

    /*
     * TRANSITION MODELS: VALIDATE STATE BEFORE TRANSITIONING
     */

    @Test
    void confirmAfterCancelledRejected() {
        Reservation reservation = makeReservation();
        reservation.cancel();
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> reservation.confirm(FIXED_CLOCK));
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    void cancelAfterConfirmedRejected() {
        Reservation reservation = makeReservation();
        reservation.confirm(FIXED_CLOCK);
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> reservation.cancel());
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
    }

    @Test
    void confirmAfterExpiredRejected() {
        Reservation reservation = makeReservation();
        reservation.expire(Clock.offset(FIXED_CLOCK, FIXED_DURATION));
        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> reservation.confirm(FIXED_CLOCK));
        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
    }

    @Test
    void repeatedCancellationRejected() {
        Reservation reservation = makeReservation();
        reservation.cancel();
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        assertThrows(
                IllegalStateException.class,
                () -> reservation.cancel());
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }
}
