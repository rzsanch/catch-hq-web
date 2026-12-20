# Renders the Catch HQ Screens preview pictures for the live TV menu boards (Rick, Dec 17 2026).
# Run by .github/workflows/tv-previews.yml on every change to tv/menu and every morning after the Toast price pull.
# Writes tv/menu/preview-<board>.jpg (first slide), preview-<board>-2.jpg ... and tv/menu/previews.json.
import asyncio, json, time, sys
from playwright.async_api import async_playwright
BASE = sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:8000'
BOARDS = ['tv1', 'tv2', 'tv3', 'logo']
async def main():
    out = {}
    async with async_playwright() as p:
        b = await p.chromium.launch()
        pg = await b.new_page(viewport={'width': 1920, 'height': 1080})
        for bd in BOARDS:
            await pg.goto(f'{BASE}/tv/menu/?b={bd}&app=1'); await pg.wait_for_timeout(4000)
            frames = await pg.evaluate("window.__frames ? window.__frames() : ['']")
            for i, q in enumerate(frames):
                if q:
                    await pg.goto(f'{BASE}/tv/menu/?b={bd}&app=1&{q}'); await pg.wait_for_timeout(4000)
                elif i:
                    pass
                name = f'tv/menu/preview-{bd}.jpg' if i == 0 else f'tv/menu/preview-{bd}-{i+1}.jpg'
                await pg.screenshot(path=name, type='jpeg', quality=82)
            out[bd] = {'n': len(frames), 'q': frames}
        # Weekday / weekend versions of boards that change on Sat & Sun (Rick, Dec 20 2026: TV 2 Family Catch card)
        for bd in ['tv2']:
            for v, we in (('wd', 0), ('we', 1)):
                await pg.goto(f'{BASE}/tv/menu/?b={bd}&app=1&we={we}'); await pg.wait_for_timeout(4000)
                await pg.screenshot(path=f'tv/menu/preview-{bd}-{v}.jpg', type='jpeg', quality=82)
        await b.close()
    out['_at'] = int(time.time())
    json.dump(out, open('tv/menu/previews.json', 'w'))
    print(json.dumps(out))
asyncio.run(main())
