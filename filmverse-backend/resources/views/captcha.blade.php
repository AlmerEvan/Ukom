<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>FilmVerse verification</title>
    <style>
        html, body {
            margin: 0;
            min-height: 100%;
            background: transparent;
            font-family: sans-serif;
        }

        body {
            display: flex;
            justify-content: center;
            align-items: flex-start;
        }
    </style>
    <script src="https://challenges.cloudflare.com/turnstile/v0/api.js" async defer></script>
</head>
<body>
<div id="turnstile-widget"></div>
<script>
    (() => {
        const siteKey = @json($siteKey);
        const action = @json($action);
        let widgetId = null;

        const reportError = (message) => {
            window.FilmVerseTurnstile?.onError(message);
        };

        window.addEventListener('load', () => {
            if (!siteKey) {
                reportError('Turnstile site key is not configured on the backend.');
                return;
            }
            if (!window.turnstile) {
                reportError('Could not load Cloudflare Turnstile. Check your connection and try again.');
                return;
            }

            widgetId = window.turnstile.render('#turnstile-widget', {
                sitekey: siteKey,
                action,
                callback: (token) => window.FilmVerseTurnstile?.onToken(token),
                'expired-callback': () => reportError('Verification expired. Please try again.'),
                'error-callback': () => reportError('Verification failed to load. Please try again.')
            });
        });

        window.filmVerseResetTurnstile = () => {
            if (window.turnstile && widgetId !== null) {
                window.turnstile.reset(widgetId);
            }
        };
    })();
</script>
</body>
</html>
