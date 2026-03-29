from docx import Document
from docx.shared import Pt, RGBColor, Inches
from docx.enum.text import WD_PARAGRAPH_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

def set_cell_background(cell, color):
    shading_elm = OxmlElement('w:shd')
    shading_elm.set(qn('w:fill'), color)
    cell._element.get_or_add_tcPr().append(shading_elm)

doc = Document()
doc.styles['Normal'].font.name = '宋体'
doc.styles['Normal']._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

# 标题
title = doc.add_heading('高三英语零基础高考冲刺计划', 0)
title.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER

# 一、词汇要求（精简）
doc.add_heading('一、词汇要求', 1)
p = doc.add_paragraph()
run = p.add_run('【核心】')
run.font.bold = True
run.font.color.rgb = RGBColor(255, 0, 0)
p.add_run('每天背50个单词，用墨墨背单词APP，优先背高频1800词。')
doc.add_paragraph('词汇是基础，不要停！哪怕每天只背10个，也要坚持。', style='List Bullet')

# 二、题型突破策略
doc.add_heading('二、题型突破策略（重点）', 1)

# 听力
doc.add_heading('1. 听力（30分）', 2)
p = doc.add_paragraph()
run = p.add_run('零基础做法：')
run.font.bold = True
run.font.color.rgb = RGBColor(255, 0, 0)

listen_table = doc.add_table(rows=4, cols=2)
listen_table.style = 'Light Grid Accent 1'
listen_data = [
    ['步骤1', '先看选项，划关键词（时间、地点、人物、数字）'],
    ['步骤2', '听的时候抓关键词，听不懂的跳过，不要纠结'],
    ['步骤3', '注意转折词but/however、否定词not/no'],
    ['练习', '每天1套真题听力，反复听3遍'],
]
for i, (k, v) in enumerate(listen_data):
    listen_table.rows[i].cells[0].text = k
    listen_table.rows[i].cells[1].text = v
    if i == 0:
        for j in range(2):
            listen_table.rows[i].cells[j].paragraphs[0].runs[0].font.bold = True
            set_cell_background(listen_table.rows[i].cells[j], '4472C4')
            listen_table.rows[i].cells[j].paragraphs[0].runs[0].font.color.rgb = RGBColor(255, 255, 255)

# 阅读理解
doc.add_heading('2. 阅读理解（40分）', 2)
p = doc.add_paragraph()
run = p.add_run('零基础做法：')
run.font.bold = True
run.font.color.rgb = RGBColor(255, 0, 0)

read_table = doc.add_table(rows=6, cols=2)
read_table.style = 'Light Grid Accent 1'
read_data = [
    ['先看题', '先看题目，再看文章，带着问题找答案'],
    ['找关键词', '题目中的关键词去文章里定位，通常在段落首尾'],
    ['排除法', '明显错的排除，剩下的选最接近的'],
    ['长难句', '主谓宾找出来，修饰成分先不看'],
    ['技巧', '同义替换是正确答案，照抄原文往往是陷阱'],
    ['练习', '每天2篇精读，1篇泛读'],
]
for i, (k, v) in enumerate(read_data):
    read_table.rows[i].cells[0].text = k
    read_table.rows[i].cells[1].text = v
    if i == 0:
        for j in range(2):
            read_table.rows[i].cells[j].paragraphs[0].runs[0].font.bold = True
            set_cell_background(read_table.rows[i].cells[j], '4472C4')
            read_table.rows[i].cells[j].paragraphs[0].runs[0].font.color.rgb = RGBColor(255, 255, 255)

# 完形填空
doc.add_heading('3. 完形填空（15分）', 2)
p = doc.add_paragraph()
run = p.add_run('零基础做法：')
run.font.bold = True
run.font.color.rgb = RGBColor(255, 0, 0)

cloze_table = doc.add_table(rows=5, cols=2)
cloze_table.style = 'Light Grid Accent 1'
cloze_data = [
    ['先通读', '快速读一遍，了解文章大意（记叙文看故事，议论文看观点）'],
    ['上下文', '80%的答案在前后3句里找，看逻辑关系'],
    '固定搭配|记常见短语：look at, depend on, pay attention to等'.split('|'),
    '词汇辨析|选项意思相近时，看哪个更符合语境'.split('|'),
    ['练习', '隔天做1篇，错题记下来背'],
]
for i, row in enumerate(cloze_data):
    if isinstance(row, list):
        cloze_table.rows[i].cells[0].text = row[0]
        cloze_table.rows[i].cells[1].text = row[1]
    else:
        cloze_table.rows[i].cells[0].text = row[0]
        cloze_table.rows[i].cells[1].text = row[1]
    if i == 0:
        for j in range(2):
            cloze_table.rows[i].cells[j].paragraphs[0].runs[0].font.bold = True
            set_cell_background(cloze_table.rows[i].cells[j], '4472C4')
            cloze_table.rows[i].cells[j].paragraphs[0].runs[0].font.color.rgb = RGBColor(255, 255, 255)

# 语法填空
doc.add_heading('4. 语法填空（15分）', 2)
p = doc.add_paragraph()
run = p.add_run('零基础做法：')
run.font.bold = True
run.font.color.rgb = RGBColor(255, 0, 0)

grammar_table = doc.add_table(rows=7, cols=2)
grammar_table.style = 'Light Grid Accent 1'
grammar_data = [
    ['给动词', '考时态或非谓语，看主语、时间状语'],
    ['不给动词', '填be动词、助动词、情态动词'],
    ['名词前', '填冠词a/an/the或形容词性物主代词'],
    ['名词后', '填复数-s/-es或所有格-s'],
    ['逗号后', '填which/who/when引导非限制性定语从句'],
    ['介词后', '填doing'],
    ['练习', '每天5题，背常考固定搭配'],
]
for i, (k, v) in enumerate(grammar_data):
    grammar_table.rows[i].cells[0].text = k
    grammar_table.rows[i].cells[1].text = v
    if i == 0:
        for j in range(2):
            grammar_table.rows[i].cells[j].paragraphs[0].runs[0].font.bold = True
            set_cell_background(grammar_table.rows[i].cells[j], '4472C4')
            grammar_table.rows[i].cells[j].paragraphs[0].runs[0].font.color.rgb = RGBColor(255, 255, 255)

# 短文改错
doc.add_heading('5. 短文改错（10分）', 2)
p = doc.add_paragraph()
run = p.add_run('零基础做法：')
run.font.bold = True
run.font.color.rgb = RGBColor(255, 0, 0)

error_table = doc.add_table(rows=9, cols=2)
error_table.style = 'Light Grid Accent 1'
error_data = [
    ['名词', '看单复数是否错误'],
    ['动词', '看时态、语态、主谓一致'],
    ['冠词', 'a/an/the是否混用或多余'],
    ['介词', '固定搭配介词是否正确'],
    ['形容词/副词', '是否用反（-ly结尾）'],
    ['连词', 'but/and/or是否正确'],
    ['非谓语', 'to do/doing/done是否正确'],
    ['多词/少词', '细心检查'],
    ['技巧', '8改1对，每行一个错'],
]
for i, (k, v) in enumerate(error_data):
    error_table.rows[i].cells[0].text = k
    error_table.rows[i].cells[1].text = v
    if i == 0:
        for j in range(2):
            error_table.rows[i].cells[j].paragraphs[0].runs[0].font.bold = True
            set_cell_background(error_table.rows[i].cells[j], '4472C4')
            error_table.rows[i].cells[j].paragraphs[0].runs[0].font.color.rgb = RGBColor(255, 255, 255)

# 书面表达
doc.add_heading('6. 书面表达（25分）', 2)
p = doc.add_paragraph()
run = p.add_run('零基础做法：')
run.font.bold = True
run.font.color.rgb = RGBColor(255, 0, 0)

write_table = doc.add_table(rows=6, cols=2)
write_table.style = 'Light Grid Accent 1'
write_data = [
    ['背模板', '开头结尾句、过渡句背熟，直接套用'],
    ['结构', '三段式：开头点题+中间论述+结尾总结'],
    ['字迹', '练衡水体，工整=加分'],
    ['高级词汇', 'good→excellent, think→believe, very→extremely'],
    ['连接词', 'however/therefore/in addition/besides一定要用'],
    ['练习', '每周写1篇，找老师或AI批改'],
]
for i, (k, v) in enumerate(write_data):
    write_table.rows[i].cells[0].text = k
    write_table.rows[i].cells[1].text = v
    if i == 0:
        for j in range(2):
            write_table.rows[i].cells[j].paragraphs[0].runs[0].font.bold = True
            set_cell_background(write_table.rows[i].cells[j], '4472C4')
            write_table.rows[i].cells[j].paragraphs[0].runs[0].font.color.rgb = RGBColor(255, 255, 255)

# 三、每日学习计划
doc.add_heading('三、每日学习计划', 1)

daily_table = doc.add_table(rows=6, cols=3)
daily_table.style = 'Light Grid Accent 1'
daily_headers = ['时间段', '内容', '时长']
daily_data = [
    ['早晨', '背50个单词', '30分钟'],
    ['上午/课间', '记5个短语', '碎片时间'],
    ['下午', '阅读2篇+完形1篇', '1小时'],
    ['晚上', '听力+语法填空', '40分钟'],
    ['周末', '1套真题+1篇作文', '3小时'],
]

for i, header in enumerate(daily_headers):
    cell = daily_table.rows[0].cells[i]
    cell.text = header
    set_cell_background(cell, '70AD47')
    for run in cell.paragraphs[0].runs:
        run.font.bold = True
        run.font.color.rgb = RGBColor(255, 255, 255)

for i, row_data in enumerate(daily_data):
    for j, data in enumerate(row_data):
        daily_table.rows[i+1].cells[j].text = data

# 四、核心注意事项
doc.add_heading('四、核心注意事项', 1)

tips = [
    ('【最重要】', '真题最重要！反复做近5年真题，错题一定要搞懂', (255, 0, 0)),
    ('【核心】', '不要追求全对，先拿简单分，难题放弃', (255, 0, 0)),
    ('【技巧】', '阅读完形先看题再读文，听力先看选项再听', (0, 0, 0)),
    ('【作文】', '模板+字迹=20分，内容其次', (0, 0, 0)),
    ('【心态】', '0基础3个月冲及格完全可能，不要放弃', (0, 128, 0)),
]

for prefix, content, color in tips:
    p = doc.add_paragraph(style='List Bullet')
    run = p.add_run(prefix)
    run.font.bold = True
    run.font.color.rgb = RGBColor(*color)
    run.font.size = Pt(11)
    p.add_run(content)

# 五、推荐资源
doc.add_heading('五、推荐资源', 1)
resources = [
    'APP：墨墨背单词（必装）',
    '词汇：高考3500词表，优先背高频1800词',
    '资料：近5年高考真题（反复做）',
    '作文：衡水体字帖+万能模板',
    '听力：历年真题听力MP3',
]
for r in resources:
    doc.add_paragraph(r, style='List Bullet')

# 结尾
doc.add_paragraph()
p = doc.add_paragraph()
run = p.add_run('坚持就是胜利！')
run.font.bold = True
run.font.size = Pt(12)
run.font.color.rgb = RGBColor(255, 0, 0)

doc.save('D:/毕业设计/src/ai-market-front/public/英语.docx')
print('Word文档创建成功！')
