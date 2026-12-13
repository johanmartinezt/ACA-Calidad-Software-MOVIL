# IEEE template audit contract

## Inputs and integrity
- Reference template: `C:\Users\User\Desktop\Docs ACA calidad software\Transactions-template-and-instructions-on-how-to-create-your-article-formatted (4).docx`
- Reference SHA-256: `EEA69BEA29FF9C6E72EABC7717CD0CB58A39EA187894D73D09D70817773D817B`
- Final document to update: `C:\Users\User\Desktop\Docs ACA calidad software\Documento_IEEE_GestCafe.docx`
- Workspace working copy: `C:\Users\User\Desktop\App Movil ACA\ieee_template_audit\Documento_IEEE_GestCafe_working.docx`
- Working-copy SHA-256 before adaptation: `83C6CFBE80A67EB9D013355F8F222C8F42EE0E66F9DBB2644E87D3DB4D7C0173`
- The reference template remains read-only and unchanged.

## Page system from the reference
- Page: US Letter, 8.50 × 11.00 in, portrait.
- Margins in both sections: left/right 0.65 in; top/bottom 0.70 in.
- Header/footer distances: 0.30 in.
- Section 1: single column, continuous section break after the author block.
- Section 2: two columns, unequal-column definition with 3.50 in each column and an explicit 0.20 in gutter (`w:col` widths 5040 twips; first-column space 288 twips). The parent `w:cols` default space is 720 twips but is overridden by the per-column definition.
- Header: right-aligned page field plus a manuscript-ID placeholder. The placeholder is template-only and must not appear in the project report; retain the page-number role without its instructional text.
- Footer: empty in the reference.

## Typography and paragraph roles
- Document title: `Title` style, centered, 24 pt, Times New Roman inherited from document defaults. The sample has decorative title runs at 20 pt; the project title should use one consistent title run.
- Author line: centered, 11 pt; IEEE suffixes are italic in the sample. The project author placeholder should be regular text.
- Abstract and index terms in the reference: 9 pt; labels are bold italic. They are not required by the project rubric, so do not add them.
- Body: `Text` style, justified, line spacing 1.05, first-line indent 202 twips (0.1403 in). The template does not explicitly declare a numeric base size for ordinary body text; inherit the template's Word default instead of inventing a value. Default font is Times New Roman.
- Main chapter heading: `Heading 1`, centered small caps, 12 pt before and 4 pt after, keep with next. Preserve the assignment's chapter wording and decimal scheme in the text.
- Section heading: `Heading 2`, italic, 6 pt before and 3 pt after, keep with next. The numbering strings in this project remain manually written; the template's matching heading list level has an empty visible marker.
- Third-level heading: `Heading 3`, italic, no added paragraph spacing in the template, keep with next. Numbering remains manually written.
- References heading: centered, all caps, 12 pt before and 4 pt after.
- Reference entries: sample uses 8 pt, justified text. IEEE permits flush-left numbers with a hanging indent; use the template sample's 270-twip (0.1875 in) hanging indent.

## Current final-document deviations
- Margins are 0.70/0.70/0.68/0.68 in instead of 0.65/0.65/0.70/0.70 in.
- Body two-column section uses equal columns with 0.25 in gutter rather than 3.50 in columns and 0.20 in gutter.
- Title is 18 pt bold instead of the template's 24 pt title role.
- Author placeholder is 10 pt italic instead of 11 pt regular.
- Body uses the local Normal style at 9 pt, line spacing 1.0, first-line indent 0.1597 in, and 4 pt after; target is the template Text style.
- Chapter and subsection headings use local bold styles rather than the template's centered-small-caps / italic heading hierarchy.
- References inherit the 9 pt body style, are left-aligned, and use a 0.22 in hanging indent with 3 pt after; target is 8 pt, justified, with the template-compatible hanging indent.
- Page number currently appears in the footer; reference uses a header page field.

## Content and edit-slot map
- Preserve all existing project title wording, author placeholder, 1.1–1.4 headings and their current text/placeholders, the complete justification text, chapters 2–3 headings, and references [1]–[3].
- Change formatting and section properties only. Do not change the bibliography text or revise the justification.
- Existing final has two sections, no tables, drawings, content controls, or comments. It has a page-number footer field and footnotes package part; preserve unrelated package parts unless a targeted format change requires otherwise.
- Original template has 229 body paragraphs, no tables, four drawing elements, and a template header. Only its styles, page system, heading roles, and bibliography treatment are reference evidence; do not copy its instructional body content into the project report.

## Fidelity gates and known limitation
- Compare section properties, style/run properties, line spacing, indents, title/author roles, references, and header/footer fields after adaptation.
- The packaged DOCX renderer was attempted on both files but cannot run because `soffice.exe` is absent from PATH. Visual page-by-page verification is therefore unresolved; do not claim a rendered comparison.
- The user has Word open on the final document. Prepare and verify the adapted copy in the workspace; replace the document in the documentation folder only after the file is no longer locked and the required write access is available.

## Adaptation prepared (not yet integrated into the Docs folder)
- Latest saved source snapshot: `C:\Users\User\Desktop\Docs ACA calidad software\Documento_IEEE_GestCafe.docx`, SHA-256 `FBCC69D8BBE28BE6601F57FAAF1AEA2812AAA2AC3B22F30F2B74115C63BF749D`.
- The latest saved source retains the same 51 body paragraphs and body text as the initial snapshot; it contains updated Word styles/metadata. The adapted output was regenerated from that latest snapshot.
- Review copy: `C:\Users\User\Desktop\App Movil ACA\ieee_template_audit\Documento_IEEE_GestCafe_adaptado.docx`, SHA-256 `C2E2B97F202F914FF7B5EC48EA9DA9A273F7F5616E9C58FE7342E7E99B8E9E8E`.
- Applied exact sample values: Title style 24 pt; author line 11 pt regular; body Text style with TNR inherited, justified, line spacing 1.05 and first-line indent 202 twips; Heading 1 12 pt before/4 pt after; Heading 2 6 pt before/3 pt after; reference entries 8 pt, justified, hanging indent 270 twips (0.1875 in); Letter page, margins 936/1008 twips, header/footer 432 twips; two-column body 5040 twips per column with 288-twip gutter.
- Kept all project paragraph text unchanged. Moved the page number to a right-aligned header field and omitted the template’s manuscript-ID instruction. The footer is empty.
- The output ZIP and all XML parts were checked for integrity and well-formedness, and all referenced styles and header relationships resolve. The original template hash is unchanged.
- Not yet copied over the Docs-folder file while the user is verifying the working version. Page-by-page render was unavailable because `soffice.exe` is not installed; Word visual review remains the final visual check.
