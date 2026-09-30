"""Generate draft course JSON that mirrors the current learning.* schema.

Run from the Android repository root: python scripts/generate_course_data.py
The files under data/ are the deliverable; this script makes IDs and output repeatable.
"""

import hashlib
import json
import unicodedata
import uuid
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "data"
REPORT = ROOT / "docs" / "bao-cao-phan-tich-thiet-ke-he-thong.html"
NAMESPACE = uuid.UUID("1148c761-678d-40d9-a50d-168297fb7af2")
SOURCE_HASH = hashlib.sha256(REPORT.read_bytes()).hexdigest()
SOURCE_PATH = "docs/bao-cao-phan-tich-thiet-ke-he-thong.html"


def uid(kind, key):
    return str(uuid.uuid5(NAMESPACE, f"{kind}:{key}"))


def write(name, value):
    OUT.mkdir(exist_ok=True)
    (OUT / name).write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def choice(prompt, correct, wrong1, wrong2, explanation, skill="reading"):
    return dict(type="multiple_choice", skill=skill, prompt=prompt,
                options=[correct, wrong1, wrong2], answer=correct, explanation=explanation)


def order(prompt, words, sentence, explanation, pinyin=None):
    return dict(type="ordering", skill="writing", prompt=prompt, words=words,
                sentence=sentence, explanation=explanation, pinyin=pinyin)


def speaking(prompt, guidance):
    return dict(type="speaking", skill="speaking", prompt=prompt, guidance=guidance)


# Each Chinese entry: code, title, objective, instructional text, lexemes
# (written form, pinyin, Vietnamese gloss, contextual example, translation), questions.
ZH = [
 ("ZH01", "Âm, pinyin và thanh điệu", "Nhận ra pinyin và thanh điệu của từ nhập môn.",
  "Pinyin ghi cách đọc; dấu đặt trên nguyên âm cho biết thanh điệu. Nghe và đối chiếu từng từ, không đọc pinyin như tiếng Việt.",
  [("你","nǐ","bạn","你好。","Xin chào."),("好","hǎo","tốt","我很好。","Tôi rất khỏe."),("妈","mā","mẹ","她是我妈。","Cô ấy là mẹ tôi."),("马","mǎ","ngựa","这是马。","Đây là con ngựa."),("我","wǒ","tôi","我是学生。","Tôi là học sinh.")],
  [choice("Pinyin của 你 là gì?","nǐ","ní","nì","你 đọc nǐ, thanh 3."),choice("Từ nào đọc mā?","妈","马","你","妈 đọc mā, thanh 1."),choice("Pinyin của 马 là gì?","mǎ","mā","mà","马 đọc mǎ, thanh 3."),choice("Từ nào nghĩa là 'tôi'?","我","好","你","我 nghĩa là tôi."),choice("好 đọc theo thanh nào?","Thanh 3","Thanh 1","Thanh 4","hǎo mang dấu thanh 3.")]),
 ("ZH02", "Chào hỏi", "Chào và đáp lại lời chào đơn giản.",
  "你好 dùng để chào một người; 你好吗? hỏi thăm sức khỏe. Có thể đáp 我很好, 谢谢.",
  [("你好","nǐ hǎo","xin chào","你好！","Xin chào!"),("谢谢","xièxie","cảm ơn","谢谢你。","Cảm ơn bạn."),("再见","zàijiàn","tạm biệt","明天见，再见！","Hẹn ngày mai, tạm biệt!"),("很","hěn","rất","我很好。","Tôi rất khỏe."),("吗","ma","trợ từ nghi vấn","你好吗？","Bạn khỏe không?")],
  [choice("Câu nào dùng để chào?","你好！","再见！","谢谢！","你好 là lời chào."),choice("你好吗？ hỏi điều gì?","Bạn khỏe không?","Bạn tên gì?","Bạn đi đâu?","吗 biến câu này thành câu hỏi thăm sức khỏe."),choice("Đáp lời 你好 bằng gì?","你好！","再见！","我不去。","Có thể đáp lại bằng cùng lời chào."),choice("Câu nào là lời cảm ơn?","谢谢！","你好！","再见！","谢谢 nghĩa là cảm ơn."),choice("Khi rời đi nói gì?","再见！","你好吗？","很好！","再见 nghĩa là tạm biệt.")]),
 ("ZH03", "Giới thiệu bản thân", "Nói tên, vai trò và viết câu giới thiệu ngắn.",
  "Mẫu 我叫 + tên dùng để nói tên; 我是 + danh từ dùng để nói vai trò. Trong câu đơn, đặt chủ ngữ trước động từ.",
  [("叫","jiào","gọi là","我叫安。","Tôi tên là An."),("名字","míngzi","tên","我的名字是安。","Tên tôi là An."),("是","shì","là","我是学生。","Tôi là học sinh."),("学生","xuésheng","học sinh","我是学生。","Tôi là học sinh."),("老师","lǎoshī","giáo viên","她是老师。","Cô ấy là giáo viên.")],
  [choice("我叫安。 nghĩa là gì?","Tôi tên là An.","Tôi là giáo viên.","Tôi khỏe.","叫 ở đây giới thiệu tên."),choice("Từ nào nghĩa là học sinh?","学生","老师","名字","学生 nghĩa là học sinh."),order("Sắp xếp: Tôi là học sinh.",["学生","我","是"],"我是学生。","Thứ tự: chủ ngữ 我 + 是 + danh từ 学生.","Wǒ shì xuésheng."),choice("Điền vào 我 ___ 学生。","是","在","有","是 nối chủ ngữ với vai trò hoặc danh từ.","writing"),choice("Muốn giới thiệu tên, dùng mẫu nào?","我叫安。","你好吗？","再见！","我叫 + tên là mẫu giới thiệu tên.")]),
 ("ZH04", "Thông tin cá nhân", "Hỏi và đáp tên, quốc tịch, nơi ở ở mức cơ bản.",
  "你叫什么名字？ hỏi tên. 你是哪国人？ hỏi quốc tịch. Trả lời bằng một câu hoàn chỉnh để người nghe biết chủ thể.",
  [("什么","shénme","gì","你叫什么名字？","Bạn tên là gì?"),("中国","Zhōngguó","Trung Quốc","她在中国。","Cô ấy ở Trung Quốc."),("越南","Yuènán","Việt Nam","我来自越南。","Tôi đến từ Việt Nam."),("人","rén","người","他是越南人。","Anh ấy là người Việt Nam."),("住","zhù","sống ở","我住在河内。","Tôi sống ở Hà Nội.")],
  [choice("你叫什么名字？ hỏi gì?","Tên của bạn","Tuổi của bạn","Giờ học","叫什么名字 hỏi tên."),choice("越南人 nghĩa là gì?","Người Việt Nam","Người Trung Quốc","Giáo viên","人 ở đây nghĩa là người."),choice("我住在河内。 nói về gì?","Nơi ở","Tên","Nghề nghiệp","住在 chỉ nơi sinh sống."),choice("Từ nào nghĩa là 'gì'?","什么","住","人","什么 dùng để hỏi thông tin."),choice("Câu nào cho biết quốc tịch?","我是越南人。","我很好。","再见！","越南人 xác định quốc tịch.")]),
 ("ZH05", "Số và số lượng", "Hiểu số 1–10 và hỏi số lượng đơn giản.",
  "Số đứng trước lượng từ và danh từ, chẳng hạn 三个人. 几 dùng khi hỏi số lượng ít.",
  [("一","yī","một","我有一本书。","Tôi có một quyển sách."),("二","èr","hai","我有二十元。","Tôi có hai mươi tệ."),("三","sān","ba","这里有三个人。","Ở đây có ba người."),("十","shí","mười","我有十本书。","Tôi có mười quyển sách."),("几","jǐ","mấy","你有几本书？","Bạn có mấy quyển sách?")],
  [choice("三 nghĩa là số nào?","3","2","10","三 là ba."),choice("十 nghĩa là số nào?","10","1","3","十 là mười."),choice("你有几本书？ hỏi gì?","Bạn có mấy quyển sách?","Bạn đọc sách nào?","Sách ở đâu?","几 hỏi số lượng."),choice("三个人 có bao nhiêu người?","3","2","10","三 đứng trước lượng từ 个."),choice("Từ nào dùng để hỏi số lượng?","几","是","住","几 nghĩa là mấy.")]),
 ("ZH06", "Gia đình", "Giới thiệu người thân bằng câu ngắn.",
  "Để giới thiệu quan hệ, dùng 这是我的 + danh từ chỉ người thân. 的 biểu thị quan hệ sở hữu hoặc liên hệ.",
  [("家","jiā","nhà/gia đình","我家有四个人。","Nhà tôi có bốn người."),("爸爸","bàba","bố","这是我爸爸。","Đây là bố tôi."),("妈妈","māma","mẹ","我妈妈是老师。","Mẹ tôi là giáo viên."),("哥哥","gēge","anh trai","我哥哥是学生。","Anh trai tôi là học sinh."),("的","de","trợ từ sở hữu","这是我的书。","Đây là sách của tôi.")],
  [choice("爸爸 nghĩa là ai?","Bố","Mẹ","Anh trai","爸爸 là bố."),choice("我的妈妈 nghĩa là gì?","Mẹ của tôi","Bố của tôi","Nhà của tôi","的 nối người sở hữu và danh từ."),choice("这是我爸爸。 nghĩa là gì?","Đây là bố tôi.","Đây là mẹ tôi.","Tôi là bố.","这是 dùng để giới thiệu người này."),choice("Từ nào nghĩa là gia đình?","家","的","哥哥","家 là nhà hoặc gia đình."),choice("哥哥 là ai?","Anh trai","Em gái","Giáo viên","哥哥 chỉ anh trai.")]),
 ("ZH07", "Ngày giờ đơn giản", "Hỏi thời điểm và nói giờ học cơ bản.",
  "现在几点？ hỏi giờ hiện tại; 今天 và 明天 chỉ ngày hôm nay và ngày mai. Đặt từ thời gian đầu hoặc trước động từ.",
  [("今天","jīntiān","hôm nay","今天我学习。","Hôm nay tôi học."),("明天","míngtiān","ngày mai","明天见。","Hẹn ngày mai."),("现在","xiànzài","bây giờ","现在八点。","Bây giờ là tám giờ."),("点","diǎn","giờ (mốc)","现在八点。","Bây giờ là tám giờ."),("学习","xuéxí","học","我学习汉语。","Tôi học tiếng Trung.")],
  [choice("现在几点？ hỏi gì?","Bây giờ mấy giờ?","Hôm nay ngày nào?","Bạn học gì?","几点 là mấy giờ."),choice("明天 nghĩa là gì?","Ngày mai","Hôm nay","Bây giờ","明天 chỉ ngày mai."),choice("现在八点。 là mấy giờ?","8 giờ","7 giờ","10 giờ","八 là tám, 点 là giờ."),choice("今天我学习。 diễn ra khi nào?","Hôm nay","Ngày mai","Hôm qua","今天 nghĩa là hôm nay."),choice("Từ nào chỉ hoạt động học?","学习","现在","点","学习 nghĩa là học.")]),
 ("ZH08", "Hoạt động hằng ngày", "Đọc và viết câu về hoạt động đơn giản.",
  "Trong câu 我每天看书, 每天 nêu tần suất mỗi ngày, 看书 là đọc sách. Hãy giữ thứ tự chủ ngữ, thời gian, hành động.",
  [("每天","měitiān","mỗi ngày","我每天看书。","Tôi đọc sách mỗi ngày."),("看","kàn","xem/đọc","我看书。","Tôi đọc sách."),("书","shū","sách","这是我的书。","Đây là sách của tôi."),("吃","chī","ăn","我吃饭。","Tôi ăn cơm."),("喝","hē","uống","我喝水。","Tôi uống nước.")],
  [choice("我每天看书。 nói về việc gì?","Đọc sách mỗi ngày","Uống nước hôm nay","Ăn cơm ngày mai","看书 là đọc sách, 每天 là mỗi ngày."),choice("喝 nghĩa là gì?","Uống","Ăn","Đọc","喝 dùng với đồ uống."),order("Sắp xếp: Tôi đọc sách mỗi ngày.",["看书","每天","我"],"我每天看书。","Chủ ngữ 我 + tần suất 每天 + hành động 看书.","Wǒ měitiān kàn shū."),choice("Điền vào 我 ___ 水。","喝","看","是","喝水 nghĩa là uống nước.","writing"),choice("每天 nghĩa là gì?","Mỗi ngày","Ngày mai","Bây giờ","每天 diễn tả tần suất hằng ngày.")]),
 ("ZH09", "Đồ vật và vị trí", "Nhận biết đồ vật quen thuộc và vị trí đơn giản.",
  "这 chỉ vật ở gần, 那 chỉ vật ở xa. 在 + vị trí dùng để nói một vật ở đâu.",
  [("桌子","zhuōzi","bàn","书在桌子上。","Sách ở trên bàn."),("椅子","yǐzi","ghế","椅子在这里。","Ghế ở đây."),("上","shàng","trên","书在桌子上。","Sách ở trên bàn."),("下","xià","dưới","书在桌子下。","Sách ở dưới bàn."),("这","zhè","này/đây","这是书。","Đây là sách.")],
  [choice("书在桌子上。 Sách ở đâu?","Trên bàn","Dưới bàn","Trên ghế","上 chỉ vị trí trên."),choice("下 nghĩa là gì?","Dưới","Trên","Ở đây","下 là dưới."),choice("椅子 là vật gì?","Ghế","Bàn","Sách","椅子 là ghế."),choice("Từ nào chỉ vật gần người nói?","这","那","下","这 nghĩa là này/đây."),choice("桌子 nghĩa là gì?","Bàn","Ghế","Cửa","桌子 là bàn.")]),
 ("ZH10", "Đồ ăn và thức uống", "Nói món ăn, thức uống và sở thích cơ bản.",
  "我喜欢 + danh từ diễn tả điều mình thích. 想 + động từ diễn tả ý muốn lúc này.",
  [("水","shuǐ","nước","我喝水。","Tôi uống nước."),("茶","chá","trà","她喝茶。","Cô ấy uống trà."),("米饭","mǐfàn","cơm","我吃米饭。","Tôi ăn cơm."),("喜欢","xǐhuan","thích","我喜欢茶。","Tôi thích trà."),("想","xiǎng","muốn","我想喝水。","Tôi muốn uống nước.")],
  [choice("我想喝水。 người nói muốn gì?","Uống nước","Ăn cơm","Uống trà","喝水 nghĩa là uống nước."),choice("米饭 nghĩa là gì?","Cơm","Trà","Nước","米饭 là cơm."),choice("Từ nào nghĩa là thích?","喜欢","想","吃","喜欢 dùng để nêu sở thích."),choice("她喝茶。 cô ấy uống gì?","Trà","Nước","Cơm","茶 là trà."),choice("我喜欢茶。 nghĩa là gì?","Tôi thích trà.","Tôi muốn ăn cơm.","Tôi không uống trà.","喜欢 là thích.")]),
 ("ZH11", "Trong lớp học", "Hiểu chỉ dẫn học tập và đáp ngắn.",
  "请 làm câu yêu cầu lịch sự hơn. 听 là nghe, 读 là đọc, 说 là nói; chú ý làm theo đúng động từ trong chỉ dẫn.",
  [("请","qǐng","xin/hãy","请听。","Xin hãy nghe."),("听","tīng","nghe","请听老师说。","Hãy nghe giáo viên nói."),("说","shuō","nói","请说汉语。","Hãy nói tiếng Trung."),("读","dú","đọc","请读这句话。","Hãy đọc câu này."),("汉语","Hànyǔ","tiếng Trung","我学习汉语。","Tôi học tiếng Trung.")],
  [choice("请听。 yêu cầu làm gì?","Nghe","Đọc","Viết","听 nghĩa là nghe."),choice("请读。 yêu cầu làm gì?","Đọc","Nghe","Nói","读 nghĩa là đọc."),choice("汉语 nghĩa là gì?","Tiếng Trung","Tiếng Anh","Tên người","汉语 là tiếng Trung."),choice("请 đứng đầu câu có tác dụng gì?","Làm lời yêu cầu lịch sự","Đổi sang quá khứ","Phủ định câu","请 là từ dùng trong lời yêu cầu lịch sự."),choice("说 nghĩa là gì?","Nói","Đọc","Nghe","说 là nói.")]),
 ("ZH12", "Ôn tập tổng hợp", "Ôn chào hỏi, gia đình, giờ giấc và câu đơn.",
  "Bài này ôn từ 11 bài trước. Đọc ngữ cảnh rồi chọn câu phù hợp; đây là bài luyện nội bộ, không phải đề HSK đầy đủ.",
  [("朋友","péngyou","bạn bè","他是我的朋友。","Anh ấy là bạn tôi."),("我们","wǒmen","chúng tôi","我们学习汉语。","Chúng tôi học tiếng Trung."),("一起","yìqǐ","cùng nhau","我们一起学习。","Chúng tôi cùng học."),("明天","míngtiān","ngày mai","明天见。","Hẹn ngày mai."),("书","shū","sách","我看书。","Tôi đọc sách.")],
  [choice("明天见。 dùng để nói gì?","Hẹn gặp ngày mai","Xin lỗi","Bạn khỏe không?","明天 là ngày mai, 见 là gặp."),choice("我们 nghĩa là gì?","Chúng tôi","Tôi","Bạn","我们 là ngôi thứ nhất số nhiều."),order("Sắp xếp: Chúng tôi cùng học.",["学习","我们","一起"],"我们一起学习。","我们 + 一起 + 学习.","Wǒmen yìqǐ xuéxí."),choice("Điền vào 我 ___ 书。","看","喝","是","看书 nghĩa là đọc sách.","writing"),choice("朋友 nghĩa là gì?","Bạn bè","Giáo viên","Gia đình","朋友 là bạn bè.")]),
]


EN_LISTENING = [
 ("EN-L01", "Nghe: đặt chỗ thư viện", "Nghe hội thoại đời sống và hoàn thành thông tin ngắn.",
  "Listen for a name, date, place and time. Write one word or a number where requested.",
  "Receptionist: Good morning, City Library. How can I help?\nStudent: I'd like to book a study room for Friday.\nReceptionist: We have Room Four at ten in the morning. What is your name?\nStudent: Maya Tran.\nReceptionist: Please bring your student card. The room is on the second floor.\nStudent: Thank you. I'll be there at ten.",
  [choice("On which day is the room booked?","Friday","Monday","Sunday","The student asks for Friday.","listening"),choice("Which room is available?","Room Four","Room Two","Room Five","The receptionist says Room Four.","listening"),choice("What time is the booking?","10:00","09:00","14:00","Ten in the morning is 10:00.","listening"),choice("What must Maya bring?","Student card","Passport","Notebook","The receptionist requests a student card.","listening"),choice("Where is the room?","Second floor","Ground floor","Third floor","The room is on the second floor.","listening")]),
 ("EN-L02", "Nghe: dịch vụ ở cơ sở học tập", "Nghe thông báo dịch vụ và chọn thông tin chính.",
  "Listen for the location, opening hours, cost and contact channel.",
  "Welcome to the Riverside Learning Centre. The help desk is beside the main entrance. It opens at nine and closes at five on weekdays. Printing costs ten cents per page. Students can borrow a laptop for one day at no charge. For help after five, send an email to the support team. The café is on the first floor, but it closes at four.",
  [choice("Where is the help desk?","Beside the main entrance","On the first floor","Outside the café","The help desk is beside the entrance.","listening"),choice("When does the help desk open?","09:00","08:00","10:00","It opens at nine.","listening"),choice("How much is printing per page?","Ten cents","One dollar","Free","Printing costs ten cents per page.","listening"),choice("How long may students borrow a laptop?","One day","One week","Two hours","The announcement says one day.","listening"),choice("How can students get help after five?","Send an email","Visit the café","Call the library","After five, students should email support.","listening")]),
 ("EN-L03", "Nghe: thảo luận bài học", "Theo dõi hai người nói về nhiệm vụ nhóm.",
  "Identify which speaker has each task, then check the deadline.",
  "Nina: We need to prepare our short presentation about urban trees. I can find two journal articles tonight.\nOmar: Good. I'll collect the photographs in the park on Saturday.\nNina: Could you also make the first slide?\nOmar: Yes, but please write the introduction.\nNina: Agreed. Let's meet at the library on Monday at three.\nOmar: The presentation is on Wednesday, so we'll have time to practise on Tuesday.",
  [choice("Who will find the journal articles?","Nina","Omar","The teacher","Nina volunteers to find articles.","listening"),choice("Who will take photographs?","Omar","Nina","The teacher","Omar will collect photographs.","listening"),choice("What will Nina write?","Introduction","First slide","Conclusion","Nina agrees to write the introduction.","listening"),choice("When will they meet?","Monday at 3","Tuesday at 3","Wednesday at 3","They agree on Monday at three.","listening"),choice("When is the presentation?","Wednesday","Monday","Saturday","Omar says it is on Wednesday.","listening")]),
]


EN_READING = [
 ("EN-R01", "Đọc: tìm thông tin", "Tìm chi tiết được nêu trực tiếp trong một đoạn học thuật ngắn.",
  "Scan the passage for exact facts. Answer from the passage, not from general knowledge.",
  "The university opened a small roof garden in 2024. Biology students measure soil temperature there twice a week. The garden contains twelve vegetable beds and six flower beds. Rainwater is collected in two tanks and used during dry weeks. The project team reports its results at the end of each month. Visitors can enter the garden on Friday afternoons, but must register at the science office first.",
  [choice("When did the roof garden open?","2024","2023","2025","The first sentence gives 2024."),choice("Who measures soil temperature?","Biology students","Visitors","Science office staff","The passage names biology students."),choice("How many vegetable beds are there?","12","6","2","There are twelve vegetable beds."),choice("What stores rainwater?","Two tanks","Six beds","One pond","Rainwater is collected in two tanks."),choice("When can visitors enter?","Friday afternoons","Monday mornings","Every evening","The passage allows visitors on Friday afternoons.")]),
 ("EN-R02", "Đọc: True / False / Not Given", "Phân biệt thông tin đúng, trái và không được nêu.",
  "True agrees with the passage; False contradicts it; Not Given means the passage does not decide it.",
  "A campus survey asked 200 students about travel to class. Eighty students usually walked, while sixty used a bicycle. The remaining students travelled by bus or train. The researchers did not ask about travel during holidays. They plan to repeat the survey next year and publish a summary online. The survey was voluntary and anonymous.",
  [choice("The survey included 200 students.","True","False","Not Given","The passage says 200 students were asked."),choice("More students cycled than walked.","False","True","Not Given","Sixty cycled; eighty walked."),choice("The survey asked about holiday travel.","False","True","Not Given","The researchers did not ask about holidays."),choice("Most bus users lived far from campus.","Not Given","True","False","No home distance for bus users is stated."),choice("Researchers will publish a summary online.","True","False","Not Given","The final plan explicitly includes an online summary.")]),
 ("EN-R03", "Đọc: chọn tiêu đề đoạn", "Ghép ý chính với tiêu đề phù hợp.",
  "Read each paragraph for its central idea before choosing a heading; a single repeated word is not enough.",
  "A. Urban gardens can make unused roofs productive. At North College, students grow herbs on a building that once had an empty flat roof.\nB. Gardens need regular care. The team checks water levels every morning and removes damaged leaves each week.\nC. The college also studies the project's effects. Students record roof temperature and compare it with a nearby roof without plants.\nD. Visitors learn from the results at monthly open days. Volunteers explain how the garden works and share a short data report.\nE. Next year the college hopes to add another garden, but funding has not yet been approved.",
  [choice("Best heading for A?","Using unused space","Daily maintenance","Funding decision","A focuses on transforming an empty roof."),choice("Best heading for B?","Daily maintenance","Sharing results","Temperature research","B describes routine garden care."),choice("Best heading for C?","Measuring effects","Future funding","Growing herbs","C describes collecting comparative temperature data."),choice("Best heading for D?","Sharing results with visitors","Daily maintenance","Finding a new roof","D focuses on open days and explaining data."),choice("Best heading for E?","An uncertain expansion","Current measurements","How to water plants","E describes a planned garden without approved funding.")]),
]


EN_WRITING = [
 ("EN-W01", "Viết: sắp xếp câu", "Sắp xếp cụm từ thành câu hoàn chỉnh theo ngữ cảnh.",
  "Tap each tile once. Start with the subject, then place the verb and remaining information. Check punctuation in the completed sentence.",
  [order("Sắp xếp: Tôi học tiếng Anh mỗi ngày.",["every day","I","English","study"],"I study English every day.","Present simple: subject I + verb study + object English + time phrase every day."),order("Sắp xếp: Cô ấy đọc ở thư viện.",["at the library","reads","She"],"She reads at the library.","Third-person singular takes reads."),order("Sắp xếp: Chúng tôi đến trường bằng xe buýt.",["by bus","go","We","to school"],"We go to school by bus.","Place destination before the travel method."),order("Sắp xếp: Họ thường học cùng nhau.",["study","They","together","often"],"They often study together.","Frequency adverb often comes before the main verb."),order("Sắp xếp: Cuộc họp bắt đầu lúc chín giờ.",["at nine","starts","The meeting"],"The meeting starts at nine.","Singular subject The meeting takes starts.")]),
 ("EN-W02", "Viết: chọn từ còn thiếu", "Chọn từ đúng để hoàn chỉnh câu theo ngữ cảnh.",
  "Read the whole sentence before choosing. Check subject–verb agreement, tense and meaning.",
  [choice("She ___ to school every day.","goes","go","going","She is third-person singular; present simple uses goes.","writing"),choice("We ___ English on Mondays.","study","studies","studying","We takes the base form study in present simple.","writing"),choice("The library ___ at six yesterday.","closed","closes","closing","Yesterday calls for past simple closed.","writing"),choice("There ___ two books on the desk.","are","is","be","Plural two books takes are.","writing"),choice("I need ___ umbrella today.","an","a","the","Umbrella begins with a vowel sound, so use an.","writing")]),
]


EN_SPEAKING = [
 ("EN-S01", "Nói: câu hỏi quen thuộc", "Trả lời câu hỏi bản thân, học tập và thói quen; nghe lại bản ghi.",
  "Speak in complete sentences. After recording, listen again and note one detail to improve. This is self practice, not an IELTS score.",
  [speaking("What do you study, and why did you choose it?","Say what you study and give one reason."),speaking("What do you usually do in the morning?","Describe one or two regular activities."),speaking("Do you prefer studying alone or with friends? Why?","State a preference and support it."),speaking("What place in your city do you like to visit?","Name a place and describe it briefly."),speaking("How often do you read in English?","Give a frequency and an example.")]),
 ("EN-S02", "Nói: cue card và thảo luận", "Nói liên tục về một trải nghiệm và trả lời câu hỏi mở rộng.",
  "For the cue card, prepare for one minute and speak for up to two minutes. Review clarity, organization, vocabulary and pronunciation yourself.",
  [speaking("Describe a place where you learned something new. Say where it was, what you learned, who helped you, and why it mattered.","Prepare for 60 seconds; speak for 1–2 minutes."),speaking("Why do some people learn better in groups?","Give at least one reason and example."),speaking("How can public libraries support learners?","Discuss a service and its effect."),speaking("Should schools teach more practical skills? Why?","Present an opinion and support it."),speaking("How might technology change learning in the future?","Describe one plausible change and a limitation.")]),
]


# English vocabulary is a selected learning aid, not an official IELTS word list.
# Pronunciation is left null until IPA has been checked by a language reviewer.
EN_VOCAB = {
 "EN-L01": [("booking","đặt chỗ"),("study room","phòng học nhóm"),("receptionist","nhân viên lễ tân"),("student card","thẻ sinh viên"),("floor","tầng")],
 "EN-L02": [("help desk","quầy hỗ trợ"),("entrance","lối vào"),("printing","dịch vụ in"),("borrow","mượn"),("support team","nhóm hỗ trợ")],
 "EN-L03": [("presentation","bài thuyết trình"),("journal article","bài báo khoa học"),("photograph","ảnh chụp"),("introduction","phần mở đầu"),("practise","luyện tập")],
 "EN-R01": [("roof garden","vườn trên mái"),("soil temperature","nhiệt độ đất"),("vegetable bed","luống rau"),("rainwater","nước mưa"),("register","đăng ký")],
 "EN-R02": [("survey","khảo sát"),("voluntary","tự nguyện"),("anonymous","ẩn danh"),("remaining","còn lại"),("publish","công bố")],
 "EN-R03": [("productive","có ích"),("maintenance","bảo trì"),("compare","so sánh"),("volunteer","tình nguyện viên"),("funding","kinh phí")],
 "EN-W01": [("every day","mỗi ngày"),("library","thư viện"),("together","cùng nhau"),("meeting","cuộc họp"),("study","học")],
 "EN-W02": [("yesterday","hôm qua"),("umbrella","ô"),("desk","bàn học"),("close","đóng cửa"),("school","trường học")],
 "EN-S01": [("prefer","thích hơn"),("habit","thói quen"),("reason","lý do"),("visit","thăm"),("example","ví dụ")],
 "EN-S02": [("cue card","thẻ gợi ý"),("experience","trải nghiệm"),("practical skill","kỹ năng thực hành"),("technology","công nghệ"),("coherence","tính mạch lạc")],
}

EN_EXAMPLES = {
 "booking":("I have a booking for Friday.","Tôi có lịch đặt chỗ vào thứ Sáu."),
 "study room":("The study room is on the second floor.","Phòng học nhóm ở tầng hai."),
 "receptionist":("The receptionist asked for my name.","Nhân viên lễ tân hỏi tên tôi."),
 "student card":("Please bring your student card.","Vui lòng mang thẻ sinh viên của bạn."),
 "floor":("The room is on the second floor.","Phòng ở tầng hai."),
 "help desk":("The help desk opens at nine.","Quầy hỗ trợ mở cửa lúc chín giờ."),
 "entrance":("Wait beside the main entrance.","Hãy đợi cạnh lối vào chính."),
 "printing":("Printing costs ten cents per page.","Dịch vụ in tốn mười xu mỗi trang."),
 "borrow":("Students can borrow a laptop.","Sinh viên có thể mượn máy tính xách tay."),
 "support team":("Email the support team after five.","Hãy gửi email cho nhóm hỗ trợ sau năm giờ."),
 "presentation":("Our presentation is on Wednesday.","Bài thuyết trình của chúng tôi vào thứ Tư."),
 "journal article":("Nina found a journal article.","Nina tìm được một bài báo khoa học."),
 "photograph":("Omar took a photograph in the park.","Omar chụp một bức ảnh trong công viên."),
 "introduction":("Nina wrote the introduction.","Nina viết phần mở đầu."),
 "practise":("We will practise on Tuesday.","Chúng tôi sẽ luyện tập vào thứ Ba."),
 "roof garden":("The roof garden opened in 2024.","Vườn trên mái mở cửa năm 2024."),
 "soil temperature":("Students measure soil temperature.","Sinh viên đo nhiệt độ đất."),
 "vegetable bed":("The garden has a vegetable bed.","Khu vườn có một luống rau."),
 "rainwater":("The team collects rainwater.","Nhóm thu nước mưa."),
 "register":("Visitors must register first.","Khách tham quan phải đăng ký trước."),
 "survey":("The survey asked 200 students.","Cuộc khảo sát hỏi 200 sinh viên."),
 "voluntary":("Taking part was voluntary.","Việc tham gia là tự nguyện."),
 "anonymous":("The survey was anonymous.","Cuộc khảo sát được thực hiện ẩn danh."),
 "remaining":("The remaining students took a bus or train.","Những sinh viên còn lại đi xe buýt hoặc tàu."),
 "publish":("Researchers will publish a summary.","Các nhà nghiên cứu sẽ công bố bản tóm tắt."),
 "productive":("The empty roof became productive.","Mái nhà trống trở nên có ích."),
 "maintenance":("The garden needs regular maintenance.","Khu vườn cần được bảo trì thường xuyên."),
 "compare":("Students compare two roofs.","Sinh viên so sánh hai mái nhà."),
 "volunteer":("A volunteer explains the results.","Một tình nguyện viên giải thích kết quả."),
 "funding":("Funding has not been approved.","Kinh phí chưa được phê duyệt."),
 "every day":("I study English every day.","Tôi học tiếng Anh mỗi ngày."),
 "library":("She reads at the library.","Cô ấy đọc sách ở thư viện."),
 "together":("They often study together.","Họ thường học cùng nhau."),
 "meeting":("The meeting starts at nine.","Cuộc họp bắt đầu lúc chín giờ."),
 "study":("We study English on Mondays.","Chúng tôi học tiếng Anh vào các thứ Hai."),
 "yesterday":("The library closed at six yesterday.","Hôm qua thư viện đóng cửa lúc sáu giờ."),
 "umbrella":("I need an umbrella today.","Hôm nay tôi cần một chiếc ô."),
 "desk":("There are two books on the desk.","Có hai quyển sách trên bàn học."),
 "close":("The library will close at six.","Thư viện sẽ đóng cửa lúc sáu giờ."),
 "school":("She goes to school every day.","Cô ấy đến trường mỗi ngày."),
 "prefer":("I prefer studying with friends.","Tôi thích học cùng bạn bè hơn."),
 "habit":("Reading is a useful habit.","Đọc sách là một thói quen có ích."),
 "reason":("Give one reason for your answer.","Hãy nêu một lý do cho câu trả lời."),
 "visit":("I visit the library on Fridays.","Tôi đến thư viện vào các thứ Sáu."),
 "example":("Give an example from your life.","Hãy đưa ra một ví dụ từ cuộc sống của bạn."),
 "cue card":("Read the cue card before speaking.","Hãy đọc thẻ gợi ý trước khi nói."),
 "experience":("Describe a learning experience.","Hãy mô tả một trải nghiệm học tập."),
 "practical skill":("Cooking is a practical skill.","Nấu ăn là một kỹ năng thực hành."),
 "technology":("Technology can support learning.","Công nghệ có thể hỗ trợ việc học."),
 "coherence":("Coherence helps listeners follow your ideas.","Tính mạch lạc giúp người nghe theo dõi ý của bạn."),
}

ZH_AUDIO = {
 "ZH01":"Nǐ. Hǎo. Mā. Mǎ. Wǒ. Hãy nghe sự khác nhau giữa mā và mǎ.",
 "ZH02":"A: 你好！你好吗？ B: 我很好，谢谢。 A: 再见！ B: 再见！",
 "ZH04":"A: 你叫什么名字？ B: 我叫安。我是越南人，住在河内。",
 "ZH05":"A: 这里有几个人？ B: 三个人。 A: 你有几本书？ B: 我有十本书。",
 "ZH07":"A: 现在几点？ B: 现在八点。 A: 明天学习吗？ B: 好，明天见。",
 "ZH10":"A: 你想喝什么？ B: 我想喝水。 A: 你喜欢茶吗？ B: 我喜欢茶。",
 "ZH11":"老师: 请听老师说。请读这句话。请说汉语。 学生: 好。",
}


def build_language(language):
    zh = language == "zh"
    curriculum_key = "hsk3-report-plan" if zh else "ielts-academic-report-plan"
    course_key = "hsk3-foundation-draft" if zh else "ielts-academic-foundation-draft"
    curriculum_id = uid("curriculum", curriculum_key)
    course_id = uid("course", course_key)
    import_id = uid("content_import", course_key)
    framework = "hsk" if zh else "ielts_academic"
    source_url = "https://www.chinesetest.cn/syllabus" if zh else "https://ielts.org/take-a-test/test-types/ielts-academic-test"
    rows = {name: [] for name in ("learning_curriculum_versions", "learning_courses", "learning_units",
                                 "learning_lessons", "learning_exercises", "learning_exercise_keys",
                                 "learning_lexemes", "learning_meanings", "learning_lesson_lexemes")}
    # source_hash is intentionally the SHA-256 of the local report used for this
    # draft plan. It is NOT presented as the checksum of the official syllabus.
    rows["learning_curriculum_versions"].append(dict(id=curriculum_id, language_code=language,
        framework_code=framework, edition="report-1.6-draft", source_url=SOURCE_PATH,
        retrieved_on="2026-09-29", source_hash=SOURCE_HASH))
    rows["learning_courses"].append(dict(id=course_id, curriculum_id=curriculum_id,
        language_code=language, slug=course_key, title="HSK 3.0 — 12 bài nền tảng" if zh else "IELTS Academic — 10 đơn vị nền tảng",
        description="Bộ bài luyện nội bộ tự biên soạn theo báo cáo 1.6; chưa phải học liệu chính thức.",
        level_label="HSK 1 — đề xuất, chờ đối chiếu đề cương" if zh else None,
        target_band=None, status="draft", import_id=import_id,
        feature_flags={"writing": True, "community": False}))
    source_references = [{"kind":"local_report","path":SOURCE_PATH,"sha256":SOURCE_HASH},
                         {"kind":"official_reference","url":source_url,"verification":"pending_content_review"}]
    groups = [ZH[i:i+4] for i in range(0,12,4)] if zh else [
        [EN_LISTENING[0], EN_LISTENING[1], EN_READING[0], EN_WRITING[0], EN_SPEAKING[0]],
        [EN_LISTENING[2], EN_READING[1], EN_READING[2], EN_WRITING[1], EN_SPEAKING[1]]]
    lexeme_ids = {}
    for unit_pos, lessons in enumerate(groups, 1):
        unit_id = uid("unit", f"{course_key}:{unit_pos}")
        rows["learning_units"].append(dict(id=unit_id, course_id=course_id,
            title=f"Mô-đun {unit_pos}: " + ("Nhập môn" if unit_pos==1 else "Mở rộng" if unit_pos==2 else "Ôn tập"), position=unit_pos))
        for lesson_pos, entry in enumerate(lessons, 1):
            code, title, objective, lesson_text = entry[:4]
            fifth = entry[4]
            sixth = entry[5] if len(entry) > 5 else None
            lesson_id = uid("lesson", f"{course_key}:{code}:1")
            skill = "mixed" if zh else ("listening" if code.startswith("EN-L") else "reading" if code.startswith("EN-R") else "writing" if code.startswith("EN-W") else "speaking")
            content = {"objective":objective, "blocks":[{"type":"text","text":lesson_text}],
                       "sourceReferences":[SOURCE_PATH], "reviewStatus":"draft"}
            if zh:
                vocabulary, exercises = fifth, sixth
                content["blocks"].append({"type":"vocabulary_intro","lexemeKeys":[f"zh:{v[0]}" for v in vocabulary]})
                if code in ZH_AUDIO:
                    content["stimuli"] = [{"id":uid("stimulus",code),"type":"audio","genre":"dialogue" if code!="ZH01" else "other",
                        "text":None,"mediaPath":None,"transcript":ZH_AUDIO[code],
                        "metadata":{"transcriptPolicy":"after_submit","assetStatus":"recording_required"}}]
            elif skill in ("listening", "reading"):
                passage, exercises = fifth, sixth
                stimulus_id = uid("stimulus", code)
                content["stimuli"] = [{"id":stimulus_id,"type":"audio" if skill=="listening" else "text",
                    "genre":"dialogue" if skill=="listening" else "other",
                    "text":None if skill=="listening" else passage,"mediaPath":None,
                    "transcript":passage if skill=="listening" else None,
                    "metadata":{"transcriptPolicy":"after_submit" if skill=="listening" else "visible",
                                "assetStatus":"recording_required" if skill=="listening" else "not_applicable"}}]
            else:
                exercises = fifth
                content["selfPractice"] = skill == "speaking"
            if not zh:
                content["blocks"].append({"type":"vocabulary_intro","lexemeKeys":[f"en:{word}" for word,_ in EN_VOCAB[code]]})
            rows["learning_lessons"].append(dict(id=lesson_id, unit_id=unit_id, course_id=course_id,
                language_code=language, stable_key=code, revision=1, supersedes_id=None,
                title=title, skill=skill, purpose="lesson", content=content,
                position=lesson_pos, estimated_minutes=8 if zh else 10, status="draft",
                import_id=import_id, published_at=None))
            if zh:
                for lex_pos, (word, pinyin, gloss, example, translation) in enumerate(vocabulary,1):
                    lex_key = f"zh:{word}"
                    if lex_key not in lexeme_ids:
                        lex_id = uid("lexeme", lex_key)
                        lexeme_ids[lex_key] = lex_id
                        rows["learning_lexemes"].append(dict(id=lex_id,language_code="zh",stable_key=lex_key,
                            text=word,normalized_text=word,pronunciation=pinyin,
                            normalized_pronunciation=unicodedata.normalize("NFD",pinyin).encode("ascii","ignore").decode().lower(),
                            pronunciation_type="pinyin",attributes={"examples":[{"id":uid("example",lex_key+":1"),
                                "text":example,"explanationLocale":"vi","translation":translation,"audioPath":None}]},import_id=import_id))
                        rows["learning_meanings"].append(dict(id=uid("meaning",lex_key+":vi:1"),lexeme_id=lex_id,
                            locale="vi",sense_index=1,gloss=gloss,part_of_speech=None))
                    rows["learning_lesson_lexemes"].append(dict(lesson_id=lesson_id,lexeme_id=lexeme_ids[lex_key],
                        language_code="zh",position=lex_pos))
            else:
                for lex_pos,(word,gloss) in enumerate(EN_VOCAB[code],1):
                    lex_key = f"en:{word}"
                    if lex_key not in lexeme_ids:
                        lex_id = uid("lexeme",lex_key)
                        lexeme_ids[lex_key] = lex_id
                        example, translation = EN_EXAMPLES[word]
                        rows["learning_lexemes"].append(dict(id=lex_id,language_code="en",stable_key=lex_key,
                            text=word,normalized_text=word.lower(),pronunciation=None,
                            normalized_pronunciation=None,pronunciation_type=None,
                            attributes={"examples":[{"id":uid("example",lex_key+":1"),"text":example,
                                "explanationLocale":"vi","translation":translation,"audioPath":None}],
                                        "pronunciationReview":"pending"},import_id=import_id))
                        rows["learning_meanings"].append(dict(id=uid("meaning",lex_key+":vi:1"),lexeme_id=lex_id,
                            locale="vi",sense_index=1,gloss=gloss,part_of_speech=None))
                    rows["learning_lesson_lexemes"].append(dict(lesson_id=lesson_id,lexeme_id=lexeme_ids[lex_key],
                        language_code="en",position=lex_pos))
            for exercise_pos, q in enumerate(exercises,1):
                ex_id = uid("exercise", f"{code}:{exercise_pos}")
                options = []
                guidance = {"vi":"Chọn đáp án rồi bấm Kiểm tra."}
                if q["type"] == "multiple_choice":
                    # Rotate the answer position so a learner cannot exploit a
                    # fixed correct option, while keeping generation repeatable.
                    rotate = (exercise_pos + lesson_pos + unit_pos) % 3
                    displayed = q["options"][rotate:] + q["options"][:rotate]
                    options = [{"id":f"o{i+1}","text":v} for i,v in enumerate(displayed)]
                    grading = {"answer":f"o{displayed.index(q['answer'])+1}"}
                elif q["type"] == "ordering":
                    options = [{"id":f"t{i+1}","text":v} for i,v in enumerate(q["words"])]
                    grading = {"acceptedSequences":[[f"t{i+1}" for i,v in sorted(enumerate(q["words"]), key=lambda x: q["sentence"].replace("。","").replace(".","").find(x[1]))]],
                               "correctSentence":q["sentence"]}
                    guidance = {"vi":"Chạm để xếp từng ô từ.","pinyin":q.get("pinyin")}
                else:
                    grading = {"mode":"self_practice","score":None}
                    guidance = {"vi":q["guidance"],"recordingRequired":True}
                exercise_skill = "listening" if zh and code in ZH_AUDIO and exercise_pos <= 2 else q["skill"]
                has_stimulus = (not zh and skill in ("listening","reading")) or (zh and exercise_skill == "listening")
                rows["learning_exercises"].append(dict(id=ex_id,lesson_id=lesson_id,course_id=course_id,
                    language_code=language,stimulus_id=uid("stimulus",code) if has_stimulus else None,
                    type=q["type"],skill=exercise_skill,difficulty="basic",prompt=q["prompt"],options=options,
                    guidance=guidance,estimated_minutes=1 if q["type"]!="speaking" else 3,position=exercise_pos,
                    grammar_point_id=None))
                if q["type"]!="speaking":
                    rows["learning_exercise_keys"].append(dict(exercise_id=ex_id,grading=grading,
                        explanation=q["explanation"],normalization_policy={"trim":True,"caseFold":False,"stripDiacritics":False}))
    # There is no dedicated stimuli table in the 53-table schema. Stimuli are
    # embedded in lesson.content; the DB trigger checks the matching UUID.
    return {"formatVersion":1,"status":"draft","languageCode":language,"importId":import_id,
            "contentImport":{"id":import_id,"manifest_key":course_key,"manifest_hash":None,
                "source_references":source_references,"authored_by":None,"reviewed_by":None,
                "reviewed_at":None,"status":"draft","validation_report":{"publicationBlocked":True}},
            "dbSchema":"learning","tables":rows,
            "publicationBlockers":["Assign an existing learning_users.id to authored_by before import.",
                "Review and record reviewer identity; verify HSK vocabulary against chosen official syllabus.",
                "Produce and license audio for listening lessons; verify transcripts against recordings. Review English IPA/examples.",
                "Implement importer and API grading contract; keep answer keys server-side."]}


def main():
    for language in ("zh","en"):
        data = build_language(language)
        # Hash the content payload, omitting the hash field itself.
        payload = json.dumps(data["tables"],ensure_ascii=False,sort_keys=True,separators=(",",":")).encode("utf-8")
        data["contentImport"]["manifest_hash"] = hashlib.sha256(payload).hexdigest()
        write(f"{language}-lessons.json",data)
    write("manifest.json",{"formatVersion":1,"status":"draft","reportVersion":"1.6",
          "reportPath":SOURCE_PATH,"reportSha256":SOURCE_HASH,"languages":["zh","en"],
          "files":["zh-lessons.json","en-lessons.json"],
          "scope":"12 HSK foundation lessons and 10 IELTS Academic foundation units; supplementary packages and assessments are separate work.",
          "note":"DB-shaped draft data. No production import or publication; review identities, source verification and audio assets remain required."})


if __name__ == "__main__":
    main()
