# myteam — multi-page website

Built from the Figma file `myteam-multi-page-website` (Home, About, Contact), fully responsive across desktop / tablet / mobile.

## Folder structure

```
myteam-website/
├── index.html          Home page
├── about.html           About page (Meet the Directors, Clients)
├── contact.html          Contact page (form)
├── css/
│   ├── reset.css         Browser reset / base defaults
│   ├── variables.css      Design tokens (colors, type, spacing) from the Figma design system
│   ├── style.css         Shared components: header, footer, buttons, hero, cards, sections
│   └── responsive.css     Tablet (≤1024px) and mobile (≤640px) breakpoints
├── js/
│   └── main.js          Mobile nav toggle, director card flip, contact form handling
└── assets/
    └── README.txt        Note on image hosting (see below)
```

## Notes

- **Images**: Photos, client logos, and icons are referenced directly from Figma's asset CDN
  (`https://www.figma.com/api/mcp/asset/...`). These links are valid for **7 days** from generation.
  For a permanent deployment, download these assets and update the `src` paths to local files in `assets/images/`.
- **Font**: Uses "Livvic" from Google Fonts (loaded via `<link>` in each page's `<head>`), matching the Figma type styles.
- **Interactions**:
  - Mobile hamburger menu (toggles `.main-nav` on screens ≤640px)
  - Director cards on the About page flip on click to reveal a quote (Aden Allan's card also has social links)
  - Contact form is client-side only (no backend) — submitting shows a confirmation message and resets the form
- **Responsive breakpoints**: Desktop (default), Tablet (≤1024px), Mobile (≤640px), matching the three Figma breakpoints for each page.
