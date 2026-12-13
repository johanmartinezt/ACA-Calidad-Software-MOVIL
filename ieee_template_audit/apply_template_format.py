import zipfile, xml.etree.ElementTree as ET, re, hashlib
from pathlib import Path

BASE = Path(r'C:\Users\User\Desktop\App Movil ACA\ieee_template_audit')
TEMPLATE = Path(r'C:\Users\User\Desktop\Docs ACA calidad software\Transactions-template-and-instructions-on-how-to-create-your-article-formatted (4).docx')
SOURCE = BASE / 'Documento_IEEE_GestCafe_working.docx'
OUTPUT = BASE / 'Documento_IEEE_GestCafe_adaptado.docx'

W_URI = 'http://schemas.openxmlformats.org/wordprocessingml/2006/main'
R_URI = 'http://schemas.openxmlformats.org/officeDocument/2006/relationships'
PKG_URI = 'http://schemas.openxmlformats.org/package/2006/relationships'
CT_URI = 'http://schemas.openxmlformats.org/package/2006/content-types'
W = '{%s}' % W_URI
R = '{%s}' % R_URI
P = '{%s}' % PKG_URI
CT = '{%s}' % CT_URI
NS = {'w': W_URI}
ET.register_namespace('w', W_URI)
ET.register_namespace('w14', 'http://schemas.microsoft.com/office/word/2010/wordml')
ET.register_namespace('r', R_URI)


def clone(element):
    return ET.fromstring(ET.tostring(element, encoding='utf-8'))


def get_p_text(p):
    return ''.join((node.text or '') for node in p.iter(W + 't'))


def child(parent, tag):
    return parent.find(W + tag)


def get_or_add(parent, tag, before=None):
    found = child(parent, tag)
    if found is not None:
        return found
    new = ET.Element(W + tag)
    if before is not None and before in list(parent):
        parent.insert(list(parent).index(before), new)
    else:
        parent.append(new)
    return new


def ensure_ppr(p):
    ppr = child(p, 'pPr')
    if ppr is None:
        ppr = ET.Element(W + 'pPr')
        p.insert(0, ppr)
    return ppr


def set_style(p, style_id, extra=None):
    ppr = ensure_ppr(p)
    sect = child(ppr, 'sectPr')
    for x in list(ppr):
        if x is not sect:
            ppr.remove(x)
    ps = ET.Element(W + 'pStyle', {W + 'val': style_id})
    ppr.insert(0, ps)
    if extra:
        for tag, attrs in extra:
            prop = ET.Element(W + tag, attrs)
            if sect is not None:
                ppr.insert(list(ppr).index(sect), prop)
            else:
                ppr.append(prop)
    return ppr


def set_run_properties(p, size=None, keep_italic=False):
    for run in p.findall(W + 'r'):
        rpr = child(run, 'rPr')
        lang = child(rpr, 'lang') if rpr is not None else None
        keep = []
        if lang is not None:
            keep.append(clone(lang))
        if keep_italic and rpr is not None:
            for tag in ('i', 'iCs'):
                el = child(rpr, tag)
                if el is not None:
                    keep.append(clone(el))
        if size is not None:
            keep.extend([ET.Element(W + 'sz', {W + 'val': str(size)}), ET.Element(W + 'szCs', {W + 'val': str(size)})])
        if keep:
            if rpr is None:
                rpr = ET.Element(W + 'rPr')
                run.insert(0, rpr)
            for x in list(rpr):
                rpr.remove(x)
            for x in keep:
                rpr.append(x)
        elif rpr is not None:
            run.remove(rpr)


def set_sections(doc):
    sects = doc.findall('.//' + W + 'sectPr')
    if len(sects) != 2:
        raise ValueError(f'Expected 2 sections, got {len(sects)}')
    for i, sec in enumerate(sects):
        # Reference layout: US Letter, portrait, 0.65 in left/right and 0.70 in top/bottom.
        pg = child(sec, 'pgSz')
        if pg is None:
            pg = ET.Element(W + 'pgSz')
            sec.insert(0, pg)
        pg.attrib.clear()
        pg.set(W + 'w', '12240'); pg.set(W + 'h', '15840')
        mar = child(sec, 'pgMar')
        if mar is None:
            mar = ET.Element(W + 'pgMar')
            sec.insert(list(sec).index(pg) + 1, mar)
        mar.attrib.clear()
        mar.set(W + 'top', '1008'); mar.set(W + 'right', '936')
        mar.set(W + 'bottom', '1008'); mar.set(W + 'left', '936')
        mar.set(W + 'header', '432'); mar.set(W + 'footer', '432'); mar.set(W + 'gutter', '0')
        typ = child(sec, 'type')
        if typ is None:
            typ = ET.Element(W + 'type')
            sec.insert(list(sec).index(mar) + 1, typ)
        typ.set(W + 'val', 'continuous')
        pgnum = child(sec, 'pgNumType')
        if pgnum is None:
            pgnum = ET.Element(W + 'pgNumType')
            sec.append(pgnum)
        pgnum.set(W + 'start', '1')
        cols = child(sec, 'cols')
        if cols is None:
            cols = ET.Element(W + 'cols')
            sec.append(cols)
        for c in list(cols):
            cols.remove(c)
        cols.attrib.clear()
        if i == 0:
            cols.set(W + 'space', '288')
            # First section is one column, like the original template's title block.
            for ref in list(sec):
                if ref.tag == W + 'headerReference' or ref.tag == W + 'footerReference':
                    sec.remove(ref)
            hdr = ET.Element(W + 'headerReference', {W + 'type': 'default', R + 'id': 'rId11'})
            sec.insert(0, hdr)
        else:
            cols.set(W + 'num', '2'); cols.set(W + 'space', '720'); cols.set(W + 'equalWidth', '0')
            cols.append(ET.Element(W + 'col', {W + 'w': '5040', W + 'space': '288'}))
            cols.append(ET.Element(W + 'col', {W + 'w': '5040', W + 'space': '0'}))
            for ref in list(sec):
                if ref.tag == W + 'footerReference':
                    sec.remove(ref)
        grid = child(sec, 'docGrid')
        if grid is not None:
            sec.remove(grid)
        order = {
            'headerReference': 0, 'footerReference': 1, 'footnotePr': 2, 'endnotePr': 3,
            'type': 4, 'pgSz': 5, 'pgMar': 6, 'paperSrc': 7, 'pgBorders': 8,
            'lnNumType': 9, 'pgNumType': 10, 'cols': 11, 'formProt': 12,
            'vAlign': 13, 'noEndnote': 14, 'titlePg': 15, 'textDirection': 16,
            'bidi': 17, 'rtlGutter': 18, 'docGrid': 19, 'printerSettings': 20}
        reordered = sorted(list(sec), key=lambda el: order.get(el.tag.split('}')[-1], 99))
        sec[:] = reordered


def serialize_xml_with_original_root(data, root):
    # Preserve the source document's complete namespace declarations and mc:Ignorable list.
    serialized = ET.tostring(root, encoding='utf-8', xml_declaration=True, short_empty_elements=True)
    source = data.decode('utf-8-sig')
    start = source.find('<w:document')
    end = source.find('>', start) + 1
    original_open = source[start:end].encode('utf-8')
    current = serialized.decode('utf-8')
    new_start = current.find('<w:document')
    new_end = current.find('>', new_start) + 1
    return current[:new_start].encode('utf-8') + original_open + current[new_end:].encode('utf-8')


with zipfile.ZipFile(SOURCE, 'r') as zin:
    parts = {item.filename: zin.read(item.filename) for item in zin.infolist()}

original_doc = ET.fromstring(parts['word/document.xml'])
body = original_doc.find('.//' + W + 'body')
paras = body.findall(W + 'p')
if len(paras) != 51:
    raise ValueError(f'Expected 51 project paragraphs, got {len(paras)}')
original_texts = [get_p_text(p) for p in paras]

for i, p in enumerate(paras):
    text = get_p_text(p)
    if i == 0:
        set_style(p, 'Title')
        set_run_properties(p)
    elif i == 1:
        set_style(p, 'Normal', [('jc', {W + 'val': 'center'})])
        set_run_properties(p, size=22)
    elif text.startswith('CAPÍTULO'):
        set_style(p, 'Heading1')
        set_run_properties(p)
    elif text.strip() == 'REFERENCIAS':
        set_style(p, 'Heading1')
        set_run_properties(p, size=16)
    elif re.match(r'^\d+\.\d+\.\d+\.', text):
        set_style(p, 'Heading3')
        set_run_properties(p)
    elif re.match(r'^\d+\.\d+\.', text):
        set_style(p, 'Heading2')
        set_run_properties(p)
    elif re.match(r'^\[\d+\]', text):
        # Exact sample treatment: 8 pt, justified, 270-twip hanging indent.
        set_style(p, 'Normal', [
            ('ind', {W + 'left': '270', W + 'hanging': '270'}),
            ('jc', {W + 'val': 'both'})])
        set_run_properties(p, size=16)
    elif not text.strip():
        set_style(p, 'Normal')
        set_run_properties(p)
    else:
        set_style(p, 'Text')
        set_run_properties(p, keep_italic=True)

set_sections(original_doc)
new_texts = [get_p_text(p) for p in body.findall(W + 'p')]
if new_texts != original_texts:
    raise ValueError('Project body text changed during formatting')

# Copy the original IEEE style definitions and associated list definitions.
parts['word/styles.xml'] = zipfile.ZipFile(TEMPLATE, 'r').read('word/styles.xml')
with zipfile.ZipFile(TEMPLATE, 'r') as tin:
    parts['word/numbering.xml'] = tin.read('word/numbering.xml')

# Build a clean IEEE-style right-aligned page-number header; omit the template-only ID instruction.
header = ET.Element(W + 'hdr')
p = ET.SubElement(header, W + 'p')
ppr = ET.SubElement(p, W + 'pPr')
ET.SubElement(ppr, W + 'jc', {W + 'val': 'right'})
ET.SubElement(ET.SubElement(p, W + 'r'), W + 'fldChar', {W + 'fldCharType': 'begin'})
r = ET.SubElement(p, W + 'r')
instr = ET.SubElement(r, W + 'instrText', {'{http://www.w3.org/XML/1998/namespace}space': 'preserve'})
instr.text = ' PAGE '
ET.SubElement(ET.SubElement(p, W + 'r'), W + 'fldChar', {W + 'fldCharType': 'separate'})
r = ET.SubElement(p, W + 'r')
ET.SubElement(r, W + 't').text = '1'
ET.SubElement(ET.SubElement(p, W + 'r'), W + 'fldChar', {W + 'fldCharType': 'end'})
parts['word/header1.xml'] = ET.tostring(header, encoding='utf-8', xml_declaration=True)

# Convert the existing page-number relationship from footer to header.
rels = ET.fromstring(parts['word/_rels/document.xml.rels'])
for rel in list(rels):
    if rel.get('Id') == 'rId8' and rel.get('Type', '').endswith('/footer'):
        rels.remove(rel)
ET.SubElement(rels, P + 'Relationship', {
    'Id': 'rId11', 'Type': 'http://schemas.openxmlformats.org/officeDocument/2006/relationships/header',
    'Target': 'header1.xml'})
ET.register_namespace('rel', PKG_URI)
parts['word/_rels/document.xml.rels'] = ET.tostring(rels, encoding='utf-8', xml_declaration=True)

# Update package content types for header and remove the now-unused footer part.
ct = ET.fromstring(parts['[Content_Types].xml'])
for el in list(ct):
    if el.get('PartName') == '/word/footer1.xml':
        ct.remove(el)
ET.SubElement(ct, CT + 'Override', {
    'PartName': '/word/header1.xml',
    'ContentType': 'application/vnd.openxmlformats-officedocument.wordprocessingml.header+xml'})
ET.register_namespace('ct', CT_URI)
parts['[Content_Types].xml'] = ET.tostring(ct, encoding='utf-8', xml_declaration=True)
parts.pop('word/footer1.xml', None)

# Serialize body with all original namespace declarations intact.
parts['word/document.xml'] = serialize_xml_with_original_root(parts['word/document.xml'], original_doc)

with zipfile.ZipFile(OUTPUT, 'w', compression=zipfile.ZIP_DEFLATED) as zout:
    for name, data in parts.items():
        zout.writestr(name, data)

# Structural fidelity gates: file integrity, paragraph text, styles, section geometry and refs.
with zipfile.ZipFile(OUTPUT, 'r') as zout:
    check_doc = ET.fromstring(zout.read('word/document.xml'))
    check_body = check_doc.find('.//' + W + 'body')
    check_paras = check_body.findall(W + 'p')
    if [get_p_text(p) for p in check_paras] != original_texts:
        raise ValueError('Output body text differs from source')
    if zout.testzip() is not None:
        raise ValueError('Corrupt zip member')
    styles = ET.fromstring(zout.read('word/styles.xml'))
    available = {s.get(W + 'styleId') for s in styles.findall(W + 'style')}
    used = [p.find(W + 'pPr/' + W + 'pStyle').get(W + 'val') for p in check_paras if p.find(W + 'pPr/' + W + 'pStyle') is not None]
    if not set(used).issubset(available):
        raise ValueError('Missing style used by a paragraph')
    sects = check_doc.findall('.//' + W + 'sectPr')
    for sec in sects:
        mar = child(sec, 'pgMar')
        assert [mar.get(W + x) for x in ('top','right','bottom','left','header','footer')] == ['1008','936','1008','936','432','432']
    cols = child(sects[1], 'cols')
    assert cols.get(W+'num') == '2' and cols.findall(W+'col')[0].get(W+'space') == '288'

print('OUTPUT', OUTPUT)
print('SHA256', hashlib.sha256(OUTPUT.read_bytes()).hexdigest())
print('PARAGRAPHS', len(original_texts), 'TEXT_PRESERVED', True)
print('STYLES', {i: check_paras[i].find(W+'pPr/'+W+'pStyle').get(W+'val') for i in [0,1,3,4,9,17,18,19,43,47,48,49,50]})
print('SECTIONS', len(sects), 'MARGINS', 'L/R 0.65 in, T/B 0.70 in', 'BODY_COLUMNS', '3.50 in / 0.20 in / 3.50 in')
print('PACKAGE_OK', True, 'HEADER', 'page field; no template instruction')

