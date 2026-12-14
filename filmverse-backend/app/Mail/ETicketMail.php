<?php

namespace App\Mail;

use App\Models\Booking;
use Illuminate\Bus\Queueable;
use Illuminate\Mail\Mailable;
use Illuminate\Mail\Mailables\Content;
use Illuminate\Mail\Mailables\Envelope;
use Illuminate\Queue\SerializesModels;

class ETicketMail extends Mailable
{
    use Queueable, SerializesModels;

    public function __construct(
        public readonly Booking $booking
    ) {}

    public function envelope(): Envelope
    {
        $filmTitle   = $this->booking->showtime?->title?->title ?? 'Film';
        $bookingCode = $this->booking->booking_code;

        return new Envelope(
            subject: "E-Ticket FilmVerse — {$filmTitle} | {$bookingCode}",
        );
    }

    public function content(): Content
    {
        return new Content(
            view: 'emails.eticket',
        );
    }
}
