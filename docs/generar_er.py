# Dibuja el diagrama entidad-relación a partir de DAO/src/main/resources/DDL.sql (tablas y llaves foráneas reales).
import re, pathlib
root = pathlib.Path(__file__).resolve().parent.parent
ddl = (root/"DAO/src/main/resources/DDL.sql").read_text()
tablas = {}
for m in re.finditer(r"CREATE TABLE (\w+) \((.*?)\n\)", ddl, re.S):
    nombre, cuerpo = m.group(1), m.group(2)
    cols = [c for c in [l.strip().split()[0] for l in cuerpo.splitlines() if l.strip() and not re.match(r"\s*(PRIMARY|CONSTRAINT|UNIQUE|INDEX|KEY|FOREIGN|REFERENCES|ON |CHECK)", l.strip(), re.I)] if re.fullmatch(r"[a-z_]+", c) and c not in ("usuario_creacion","fecha_creacion","usuario_modificacion","fecha_modificacion")]
    fks = re.findall(r"FOREIGN KEY \((\w+)\)\s*REFERENCES (\w+)", cuerpo)
    tablas[nombre] = (cols, fks)
pos = {"DIRECCION_ENVIO":(0,0),"USUARIO":(1.5,0),"SEGUIMIENTO":(3,0),
       "METODO_PAGO":(0,1),"PEDIDO":(1,1),"LIBRO_GUARDADO":(2,1),"RESENA":(3,1),
       "PAGO":(0,2),"ITEM_PEDIDO":(1,2),"LIBRO":(2,2),"CATEGORIA":(3,2)}
mio = {"PEDIDO","PAGO","ITEM_PEDIDO","METODO_PAGO","USUARIO"}
W,GX,X0,Y0,GAP = 230,300,40,90,60
def filas(n):
    cols, fks = tablas[n]; fkc = {c for c,_ in fks}
    clave = [("PK",c) for c in cols if c=="id"] + [("FK",c) for c in cols if c in fkc]
    otras = [("",c) for c in cols if c!="id" and c not in fkc]
    out = clave + otras[:3]
    if len(otras) > 3: out.append(("", f"… {len(otras)-3} columnas más"))
    return out
alto_fila = {}
for n,(c,r) in pos.items(): alto_fila[r] = max(alto_fila.get(r,0), 44+18*len(filas(n)))
ys = {0:Y0}; ys[1]=ys[0]+alto_fila[0]+GAP; ys[2]=ys[1]+alto_fila[1]+GAP
def box(n):
    c,r = pos[n]; return X0+c*GX, ys[r], W, 44+18*len(filas(n))
def esc(s): return s.replace("&","&amp;").replace("<","&lt;")
lineas, cajas = [], []
for n,(cols,fks) in tablas.items():
    for col,ref in fks:
        x1,y1,w1,h1 = box(n); x2,y2,w2,h2 = box(ref)
        a=(x1+w1/2,y1+h1/2); b=(x2+w2/2,y2+h2/2)
        if n==ref: continue
        lineas.append(f'<line x1="{a[0]:.0f}" y1="{a[1]:.0f}" x2="{b[0]:.0f}" y2="{b[1]:.0f}" stroke="#94A3B8" stroke-width="1.5"/>')
for n,(cols,fks) in tablas.items():
    x,y,w,h = box(n); acc = n in mio
    fkc = {c for c,_ in fks}
    s = f'<g><rect x="{x}" y="{y}" width="{w}" height="{h}" rx="10" fill="#fff" stroke="{"#2563EB" if acc else "#CBD5E1"}" stroke-width="{2 if acc else 1.2}"/>'
    s += f'<rect x="{x}" y="{y}" width="{w}" height="32" rx="10" fill="{"#2563EB" if acc else "#F1F5F9"}"/><rect x="{x}" y="{y+22}" width="{w}" height="10" fill="{"#2563EB" if acc else "#F1F5F9"}"/>'
    s += f'<text x="{x+14}" y="{y+21}" font-size="14" font-weight="600" fill="{"#fff" if acc else "#0F172A"}">{n}</text>'
    for i,(tag,c) in enumerate(filas(n)):
        s += f'<text x="{x+14}" y="{y+52+18*i}" font-size="12.5" fill="{"#2563EB" if tag else ("#94A3B8" if c.startswith("…") else "#475569")}" font-family="ui-monospace,SFMono-Regular,Menlo,monospace">{(tag+" ") if tag else ""}{esc(c)}</text>'
    cajas.append(s+"</g>")
alto = max(box(n)[1]+box(n)[3] for n in tablas)+60
svg = f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {X0*2+3*GX+W} {alto}" width="{X0*2+3*GX+W}" height="{alto}" font-family="-apple-system,'Segoe UI','Noto Sans',Helvetica,Arial,sans-serif">
<rect width="100%" height="100%" rx="16" fill="#F8FAFC"/>
<text x="{X0}" y="50" font-size="20" font-weight="600" fill="#0F172A">Base de datos de BookShop</text>
<text x="{X0+290}" y="50" font-size="14" fill="#64748B">11 tablas · en azul, las que usan el pago y los reportes</text>
{"".join(lineas)}{"".join(cajas)}</svg>'''
(root/"docs/modelo-datos.svg").write_text(svg); print("ok", len(tablas), "tablas")
