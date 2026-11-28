# Writes assets/pack-tree/lang/*.json. Fields: new group, expand all, collapse all, create group,
# create group (%s), remove group, group name, narration open, narration closed, then (EXTRA)
# edit groups and rename group.
import json, os, sys
T = {
 "en_us": ["New Group","Expand All","Collapse All","Create Group","Create Group (%s)","Remove Group","Group Name","Group %s, %s packs, expanded","Group %s, %s packs, collapsed"],
 "pl_pl": ["Nowa grupa","Rozwiń wszystkie","Zwiń wszystkie","Stwórz grupę","Stwórz grupę (%s)","Usuń grupę","Nazwa grupy","Grupa %s, paczki: %s, rozwinięta","Grupa %s, paczki: %s, zwinięta"],
 "de_de": ["Neue Gruppe","Alle ausklappen","Alle einklappen","Gruppe erzeugen","Gruppe erzeugen (%s)","Gruppe entfernen","Name der Gruppe","Gruppe %s, %s Pakete, ausgeklappt","Gruppe %s, %s Pakete, eingeklappt"],
 "fr_fr": ["Nouveau groupe","Tout déplier","Tout replier","Créer le groupe","Créer le groupe (%s)","Retirer le groupe","Nom du groupe","Groupe %s, %s packs, déplié","Groupe %s, %s packs, replié"],
 "es_es": ["Nuevo grupo","Desplegar todo","Plegar todo","Crear grupo","Crear grupo (%s)","Eliminar grupo","Nombre del grupo","Grupo %s, %s paquetes, desplegado","Grupo %s, %s paquetes, plegado"],
 "it_it": ["Nuovo gruppo","Espandi tutto","Comprimi tutto","Crea gruppo","Crea gruppo (%s)","Rimuovi gruppo","Nome del gruppo","Gruppo %s, %s pacchetti, espanso","Gruppo %s, %s pacchetti, compresso"],
 "pt_br": ["Novo grupo","Expandir tudo","Recolher tudo","Criar grupo","Criar grupo (%s)","Remover grupo","Nome do grupo","Grupo %s, %s pacotes, expandido","Grupo %s, %s pacotes, recolhido"],
 "pt_pt": ["Novo grupo","Expandir tudo","Recolher tudo","Criar grupo","Criar grupo (%s)","Remover grupo","Nome do grupo","Grupo %s, %s pacotes, expandido","Grupo %s, %s pacotes, recolhido"],
 "nl_nl": ["Nieuwe groep","Alles uitklappen","Alles inklappen","Groep creëren","Groep creëren (%s)","Groep verwijderen","Groepsnaam","Groep %s, %s pakketten, uitgeklapt","Groep %s, %s pakketten, ingeklapt"],
 "sv_se": ["Ny grupp","Fäll ut alla","Fäll ihop alla","Skapa grupp","Skapa grupp (%s)","Ta bort grupp","Namn på grupp","Grupp %s, %s paket, utfälld","Grupp %s, %s paket, ihopfälld"],
 "da_dk": ["Ny gruppe","Fold alle ud","Fold alle sammen","Opret gruppe","Opret gruppe (%s)","Fjern gruppe","Gruppenavn","Gruppe %s, %s pakker, foldet ud","Gruppe %s, %s pakker, foldet sammen"],
 "no_no": ["Ny gruppe","Utvid alle","Skjul alle","Opprett gruppe","Opprett gruppe (%s)","Fjern gruppe","Gruppenavn","Gruppe %s, %s pakker, utvidet","Gruppe %s, %s pakker, skjult"],
 "fi_fi": ["Uusi ryhmä","Laajenna kaikki","Kutista kaikki","Luo ryhmä","Luo ryhmä (%s)","Poista ryhmä","Ryhmän nimi","Ryhmä %s, %s pakettia, laajennettu","Ryhmä %s, %s pakettia, kutistettu"],
 "cs_cz": ["Nová skupina","Rozbalit vše","Sbalit vše","Vytvořit skupinu","Vytvořit skupinu (%s)","Odebrat skupinu","Název skupiny","Skupina %s, balíčky: %s, rozbalená","Skupina %s, balíčky: %s, sbalená"],
 "sk_sk": ["Nová skupina","Rozbaliť všetko","Zbaliť všetko","Vytvoriť skupinu","Vytvoriť skupinu (%s)","Odobrať skupinu","Názov skupiny","Skupina %s, balíčky: %s, rozbalená","Skupina %s, balíčky: %s, zbalená"],
 "hu_hu": ["Új csoport","Összes kibontása","Összes összecsukása","Csoport létrehozása","Csoport létrehozása (%s)","Csoport eltávolítása","Csoport neve","%s csoport, %s csomag, kibontva","%s csoport, %s csomag, összecsukva"],
 "ro_ro": ["Grup nou","Extinde tot","Restrânge tot","Creează grupul","Creează grupul (%s)","Elimină grupul","Numele grupului","Grupul %s, %s pachete, extins","Grupul %s, %s pachete, restrâns"],
 "ru_ru": ["Новая группа","Развернуть все","Свернуть все","Создать группу","Создать группу (%s)","Удалить группу","Название группы","Группа %s, наборов: %s, развёрнута","Группа %s, наборов: %s, свёрнута"],
 "uk_ua": ["Нова група","Розгорнути все","Згорнути все","Створити групу","Створити групу (%s)","Видалити групу","Назва групи","Група %s, пакетів: %s, розгорнута","Група %s, пакетів: %s, згорнута"],
 "be_by": ["Новая група","Разгарнуць усё","Згарнуць усё","Стварыць групу","Стварыць групу (%s)","Выдаліць групу","Назва групы","Група %s, набораў: %s, разгорнута","Група %s, набораў: %s, згорнута"],
 "bg_bg": ["Нова група","Разгъни всички","Свий всички","Създай група","Създай група (%s)","Премахни групата","Име на групата","Група %s, пакети: %s, разгъната","Група %s, пакети: %s, свита"],
 "sr_sp": ["Нова група","Прошири све","Скупи све","Направи групу","Направи групу (%s)","Уклони групу","Име групе","Група %s, пакета: %s, проширена","Група %s, пакета: %s, скупљена"],
 "hr_hr": ["Nova grupa","Proširi sve","Sažmi sve","Stvori grupu","Stvori grupu (%s)","Ukloni grupu","Naziv grupe","Grupa %s, paketa: %s, proširena","Grupa %s, paketa: %s, sažeta"],
 "sl_si": ["Nova skupina","Razširi vse","Strni vse","Ustvari skupino","Ustvari skupino (%s)","Odstrani skupino","Ime skupine","Skupina %s, paketov: %s, razširjena","Skupina %s, paketov: %s, strnjena"],
 "lt_lt": ["Nauja grupė","Išskleisti viską","Suskleisti viską","Sukurti grupę","Sukurti grupę (%s)","Pašalinti grupę","Grupės pavadinimas","Grupė %s, paketų: %s, išskleista","Grupė %s, paketų: %s, suskleista"],
 "lv_lv": ["Jauna grupa","Izvērst visu","Sakļaut visu","Izveidot grupu","Izveidot grupu (%s)","Noņemt grupu","Grupas nosaukums","Grupa %s, pakas: %s, izvērsta","Grupa %s, pakas: %s, sakļauta"],
 "et_ee": ["Uus rühm","Laienda kõik","Ahenda kõik","Loo rühm","Loo rühm (%s)","Eemalda rühm","Rühma nimi","Rühm %s, pakke: %s, laiendatud","Rühm %s, pakke: %s, ahendatud"],
 "el_gr": ["Νέα ομάδα","Ανάπτυξη όλων","Σύμπτυξη όλων","Δημιουργία ομάδας","Δημιουργία ομάδας (%s)","Αφαίρεση ομάδας","Όνομα ομάδας","Ομάδα %s, πακέτα: %s, ανεπτυγμένη","Ομάδα %s, πακέτα: %s, συμπτυγμένη"],
 "tr_tr": ["Yeni Grup","Tümünü Genişlet","Tümünü Daralt","Grup Oluştur","Grup Oluştur (%s)","Grubu Kaldır","Grup Adı","Grup %s, %s paket, genişletilmiş","Grup %s, %s paket, daraltılmış"],
 "ca_es": ["Grup nou","Desplega-ho tot","Plega-ho tot","Crea el grup","Crea el grup (%s)","Elimina el grup","Nom del grup","Grup %s, %s paquets, desplegat","Grup %s, %s paquets, plegat"],
 "gl_es": ["Novo grupo","Despregar todo","Pregar todo","Crear grupo","Crear grupo (%s)","Eliminar grupo","Nome do grupo","Grupo %s, %s paquetes, despregado","Grupo %s, %s paquetes, pregado"],
 "id_id": ["Grup Baru","Bentangkan Semua","Ciutkan Semua","Buat Grup","Buat Grup (%s)","Hapus Grup","Nama Grup","Grup %s, %s paket, dibentangkan","Grup %s, %s paket, diciutkan"],
 "ms_my": ["Kumpulan Baharu","Kembangkan Semua","Runtuhkan Semua","Cipta Kumpulan","Cipta Kumpulan (%s)","Buang Kumpulan","Nama Kumpulan","Kumpulan %s, %s pek, dikembangkan","Kumpulan %s, %s pek, diruntuhkan"],
 "vi_vn": ["Nhóm mới","Mở rộng tất cả","Thu gọn tất cả","Tạo nhóm","Tạo nhóm (%s)","Xóa nhóm","Tên nhóm","Nhóm %s, %s gói, đã mở rộng","Nhóm %s, %s gói, đã thu gọn"],
 "th_th": ["กลุ่มใหม่","ขยายทั้งหมด","ยุบทั้งหมด","สร้างกลุ่ม","สร้างกลุ่ม (%s)","ลบกลุ่ม","ชื่อกลุ่ม","กลุ่ม %s, %s แพ็ก, ขยายอยู่","กลุ่ม %s, %s แพ็ก, ยุบอยู่"],
 "ja_jp": ["新しいグループ","すべて展開","すべて折りたたむ","グループを作成","グループを作成 (%s)","グループを削除","グループ名","グループ %s、%s 個のパック、展開","グループ %s、%s 個のパック、折りたたみ"],
 "ko_kr": ["새 그룹","모두 펼치기","모두 접기","그룹 생성","그룹 생성 (%s)","그룹 제거","그룹 이름","그룹 %s, 팩 %s개, 펼쳐짐","그룹 %s, 팩 %s개, 접힘"],
 "zh_cn": ["新建分组","全部展开","全部折叠","创建分组","创建分组（%s）","移除分组","分组名称","分组 %s，%s 个包，已展开","分组 %s，%s 个包，已折叠"],
 "zh_tw": ["新增群組","全部展開","全部收合","建立群組","建立群組（%s）","移除群組","群組名稱","群組 %s，%s 個包，已展開","群組 %s，%s 個包，已收合"],
 "he_il": ["קבוצה חדשה","הרחב הכל","כווץ הכל","צור קבוצה","צור קבוצה (%s)","הסר קבוצה","שם הקבוצה","קבוצה %s, %s חבילות, מורחבת","קבוצה %s, %s חבילות, מכווצת"],
 "ar_sa": ["مجموعة جديدة","توسيع الكل","طي الكل","إنشاء مجموعة","إنشاء مجموعة (%s)","إزالة المجموعة","اسم المجموعة","المجموعة %s، %s حزم، موسعة","المجموعة %s، %s حزم، مطوية"],
 "fa_ir": ["گروه جدید","باز کردن همه","بستن همه","ساخت گروه","ساخت گروه (%s)","حذف گروه","نام گروه","گروه %s، %s بسته، باز","گروه %s، %s بسته، بسته"],
 "hi_in": ["नया समूह","सभी फैलाएँ","सभी समेटें","समूह बनाएँ","समूह बनाएँ (%s)","समूह हटाएँ","समूह का नाम","समूह %s, %s पैक, फैला हुआ","समूह %s, %s पैक, समेटा हुआ"],
 "af_za": ["Nuwe groep","Vou alles oop","Vou alles toe","Skep groep","Skep groep (%s)","Verwyder groep","Groepnaam","Groep %s, %s pakke, oopgevou","Groep %s, %s pakke, toegevou"],
 "is_is": ["Nýr hópur","Fella allt út","Fella allt saman","Búa til hóp","Búa til hóp (%s)","Fjarlægja hóp","Heiti hóps","Hópur %s, %s pakkar, útfelldur","Hópur %s, %s pakkar, samanfelldur"],
 "eo_uy": ["Nova grupo","Malfaldi ĉiujn","Faldi ĉiujn","Krei grupon","Krei grupon (%s)","Forigi grupon","Nomo de grupo","Grupo %s, %s pakoj, malfaldita","Grupo %s, %s pakoj, faldita"],
 "fil_ph": ["Bagong Grupo","Palawakin Lahat","Itiklop Lahat","Gumawa ng Grupo","Gumawa ng Grupo (%s)","Alisin ang Grupo","Pangalan ng Grupo","Grupo %s, %s pack, nakabukas","Grupo %s, %s pack, nakatiklop"],
}
COPY = {"de_at":"de_de","de_ch":"de_de","fr_ca":"fr_fr","fr_ch":"fr_fr","es_ar":"es_es","es_cl":"es_es","es_ec":"es_es","es_mx":"es_es","es_uy":"es_es","es_ve":"es_es","nl_be":"nl_nl","nn_no":"no_no","zh_hk":"zh_tw","en_gb":"en_us","en_au":"en_us","en_ca":"en_us","en_nz":"en_us","sr_cs":None,"tl_ph":"fil_ph","be_latn":None}
EXTRA = {'en_us': ['Edit Groups', 'Rename Group'], 'pl_pl': ['Edytuj grupy', 'Zmień nazwę grupy'], 'de_de': ['Gruppen bearbeiten', 'Gruppe umbenennen'], 'fr_fr': ['Modifier les groupes', 'Renommer le groupe'], 'es_es': ['Editar grupos', 'Renombrar grupo'], 'it_it': ['Modifica gruppi', 'Rinomina gruppo'], 'pt_br': ['Editar grupos', 'Renomear grupo'], 'pt_pt': ['Editar grupos', 'Mudar o nome do grupo'], 'nl_nl': ['Groepen bewerken', 'Groep hernoemen'], 'sv_se': ['Redigera grupper', 'Byt namn på grupp'], 'da_dk': ['Rediger grupper', 'Omdøb gruppe'], 'no_no': ['Rediger grupper', 'Gi nytt navn til gruppe'], 'fi_fi': ['Muokkaa ryhmiä', 'Nimeä ryhmä uudelleen'], 'cs_cz': ['Upravit skupiny', 'Přejmenovat skupinu'], 'sk_sk': ['Upraviť skupiny', 'Premenovať skupinu'], 'hu_hu': ['Csoportok szerkesztése', 'Csoport átnevezése'], 'ro_ro': ['Editează grupurile', 'Redenumește grupul'], 'ru_ru': ['Изменить группы', 'Переименовать группу'], 'uk_ua': ['Редагувати групи', 'Перейменувати групу'], 'be_by': ['Рэдагаваць групы', 'Перайменаваць групу'], 'bg_bg': ['Редактирай групите', 'Преименувай групата'], 'sr_sp': ['Уреди групе', 'Преименуј групу'], 'hr_hr': ['Uredi grupe', 'Preimenuj grupu'], 'sl_si': ['Uredi skupine', 'Preimenuj skupino'], 'lt_lt': ['Redaguoti grupes', 'Pervadinti grupę'], 'lv_lv': ['Rediģēt grupas', 'Pārdēvēt grupu'], 'et_ee': ['Muuda rühmi', 'Nimeta rühm ümber'], 'el_gr': ['Επεξεργασία ομάδων', 'Μετονομασία ομάδας'], 'tr_tr': ['Grupları Düzenle', 'Grubu Yeniden Adlandır'], 'ca_es': ['Edita els grups', 'Canvia el nom del grup'], 'gl_es': ['Editar grupos', 'Renomear grupo'], 'id_id': ['Edit Grup', 'Ganti Nama Grup'], 'ms_my': ['Sunting Kumpulan', 'Namakan Semula Kumpulan'], 'vi_vn': ['Chỉnh sửa nhóm', 'Đổi tên nhóm'], 'th_th': ['แก้ไขกลุ่ม', 'เปลี่ยนชื่อกลุ่ม'], 'ja_jp': ['グループを編集', 'グループ名を変更'], 'ko_kr': ['그룹 편집', '그룹 이름 변경'], 'zh_cn': ['编辑分组', '重命名分组'], 'zh_tw': ['編輯群組', '重新命名群組'], 'he_il': ['ערוך קבוצות', 'שנה שם קבוצה'], 'ar_sa': ['تعديل المجموعات', 'إعادة تسمية المجموعة'], 'fa_ir': ['ویرایش گروه\u200cها', 'تغییر نام گروه'], 'hi_in': ['समूह संपादित करें', 'समूह का नाम बदलें'], 'af_za': ['Wysig groepe', 'Hernoem groep'], 'is_is': ['Breyta hópum', 'Endurnefna hóp'], 'eo_uy': ['Redakti grupojn', 'Renomi grupon'], 'fil_ph': ['I-edit ang mga Grupo', 'Palitan ang Pangalan ng Grupo']}
KEYS = ["new_group","expand_all","collapse_all","confirm","confirm.count","ungroup","name.label","narration.open","narration.closed","edit_groups","rename"]
out = sys.argv[1]
os.makedirs(out, exist_ok=True)
for f in os.listdir(out):
    if f.endswith(".json"): os.remove(os.path.join(out, f))
def write(lang, values):
    d = {f"pack-tree.{k}": v for k, v in zip(KEYS, values)}
    with open(os.path.join(out, f"{lang}.json"), "w", encoding="utf-8") as fh:
        json.dump(d, fh, ensure_ascii=False, indent="\t"); fh.write("\n")
for lang in T:
    T[lang] = T[lang] + EXTRA[lang]
for lang, vals in T.items():
    assert len(vals) == len(KEYS), lang
    write(lang, vals)
for lang, src in COPY.items():
    if src: write(lang, T[src])
print(len(os.listdir(out)), "files")
