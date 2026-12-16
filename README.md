# catch-hq-web
The Catch HQ web sign-in page (no data stored here)

## The iPhone/Android app
The Catch HQ app shows this same `index.html`. After pushing a change here, start the app update right away with
`gh api -X POST repos/rzsanch/thecatch-hq/actions/workflows/update.yml/dispatches -f ref=main` (it also checks for website changes every 2 hours on its own).
