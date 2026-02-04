-- Batch add more competitions for the competition hall
-- Starting IDs from 106 to continue from V6 seed data

INSERT INTO competitions (id, title, summary, organizer_id, status, tags, registration_start, registration_end, event_start, event_end) VALUES
(106, '全国大学生智能汽车竞赛', '旨在激发大学生从事科学研究与探索的兴趣和潜能，培养大学生的综合知识运用能力、工程实践能力和创新精神。', 1, '报名中', '{"level": "国家级", "category": "机器人/电子", "url": "https://smartcar.cdstm.cn/", "img": "https://dummyimage.com/200x200/e74c3c/ffffff?text=SmartCar"}', NOW(), '2025-06-30 23:59:59', '2025-07-15 09:00:00', '2025-08-20 18:00:00'),

(107, '蓝桥杯全国软件和信息技术专业人才大赛', '工信部人才交流中心主办，旨在促进软件和信息领域专业技术人才培养，提升高校毕业生的就业竞争力。', 1, '报名中', '{"level": "省部级", "category": "计算机/IT", "url": "https://dasai.lanqiao.cn/", "img": "https://dummyimage.com/200x200/3498db/ffffff?text=Lanqiao"}', NOW(), '2025-04-15 23:59:59', '2025-05-01 09:00:00', '2025-06-01 18:00:00'),

(108, '全国大学生电子设计竞赛', '教育部高等教育司、工业和信息化部人事教育司共同主办的全国性大学生科技竞赛活动。', 1, '预热中', '{"level": "国家级", "category": "机器人/电子", "url": "http://www.nuedc.com.cn/", "img": "https://dummyimage.com/200x200/f1c40f/ffffff?text=Electronics"}', '2025-05-01 00:00:00', '2025-08-01 23:59:59', '2025-08-10 08:00:00', '2025-08-14 20:00:00'),

(109, '中国机器人大赛', '国内影响力最大、综合技术水平最高的机器人学科竞赛之一。', 1, '进行中', '{"level": "国家级", "category": "机器人/电子", "url": "http://www.rcccaa.org/", "img": "https://dummyimage.com/200x200/9b59b6/ffffff?text=Robot"}', '2024-12-01 00:00:00', '2025-03-31 23:59:59', '2025-01-01 00:00:00', '2025-04-30 23:59:59'),

(110, '挑战杯全国大学生课外学术科技作品竞赛', '被誉为中国大学生学生科技创新创业的“奥林匹克”盛会。', 1, '报名中', '{"level": "国家级", "category": "综合", "url": "http://www.tiaozhanbei.net/", "img": "https://dummyimage.com/200x200/34495e/ffffff?text=ChallengeCup"}', NOW(), '2025-06-01 23:59:59', '2025-09-01 09:00:00', '2025-11-20 18:00:00'),

(111, '全国大学生英语竞赛(NECCS)', '我国唯一的大学生英语综合能力竞赛，分A、B、C、D四个类别。', 1, '已结束', '{"level": "国家级", "category": "语言文学", "url": "http://www.chinaneccs.cn/", "img": "https://dummyimage.com/200x200/16a085/ffffff?text=English"}', '2024-09-01 00:00:00', '2024-11-30 23:59:59', '2024-12-10 09:00:00', '2024-12-10 12:00:00'),

(112, '大学生广告艺术大赛', '全国规模最大、覆盖高等院校最广、参与师生人数最多的国家级大学生赛事。', 1, '报名中', '{"level": "省部级", "category": "艺术设计", "url": "http://www.sun-ada.net/", "img": "https://dummyimage.com/200x200/d35400/ffffff?text=Art"}', NOW(), '2025-06-15 23:59:59', '2025-07-01 00:00:00', '2025-08-31 23:59:59'),

(113, '全国三维数字化创新设计大赛', '以“3D设计”为载体，体现“创新”精神，覆盖工业、文创、人居等多领域。', 1, '预热中', '{"level": "国家级", "category": "艺术设计", "url": "https://3dshow.3ddl.net/", "img": "https://dummyimage.com/200x200/7f8c8d/ffffff?text=3D+Design"}', '2025-04-15 00:00:00', '2025-10-30 23:59:59', '2025-11-01 00:00:00', '2025-12-10 18:00:00'),

(114, '美国大学生数学建模竞赛(MCM/ICM)', '各类数学建模竞赛之鼻祖，国际级赛事，含金量极高。', 1, '已结束', '{"level": "国际级", "category": "数学建模", "url": "https://www.comap.com/undergraduate/contests/mcm", "img": "https://dummyimage.com/200x200/2c3e50/ffffff?text=MCM"}', '2025-01-01 00:00:00', '2025-02-15 23:59:59', '2025-02-16 06:00:00', '2025-02-20 09:00:00'),

(115, 'Kaggle大数据/机器学习竞赛', '全球顶级的数据科学与机器学习竞赛平台，企业发布真实数据问题。', 1, '进行中', '{"level": "国际级", "category": "计算机/IT", "url": "https://www.kaggle.com/", "img": "https://dummyimage.com/200x200/2980b9/ffffff?text=Kaggle"}', NOW(), '2025-12-31 23:59:59', NOW(), '2025-12-31 23:59:59'),

(116, '全国大学生机械创新设计大赛', '培养大学生进行机械设计和创新制作能力的科技活动。', 1, '预热中', '{"level": "国家级", "category": "工程机械", "url": "http://umic.ckcest.cn/", "img": "https://dummyimage.com/200x200/8e44ad/ffffff?text=Mechanic"}', '2025-09-01 00:00:00', '2026-05-30 23:59:59', '2026-06-01 00:00:00', '2026-07-20 18:00:00'),

(117, '全国海洋航行器设计与制作大赛', '围绕海洋航行器的设计与制作，涵盖船舶、水下航行器等。', 1, '报名中', '{"level": "省部级", "category": "工程机械", "url": "http://www.cmvc.com.cn/", "img": "https://dummyimage.com/200x200/27ae60/ffffff?text=Ocean"}', NOW(), '2025-07-20 23:59:59', '2025-08-10 09:00:00', '2025-08-15 17:00:00'),

(118, '中国大学生计算机设计大赛', '涵盖软件应用与开发、微课与教学辅助、数字媒体设计等多个领域。', 1, '报名中', '{"level": "国家级", "category": "计算机/IT", "url": "http://www.jsjds.com.cn/", "img": "https://dummyimage.com/200x200/c0392b/ffffff?text=ComputerDesign"}', NOW(), '2025-05-10 23:59:59', '2025-07-15 09:00:00', '2025-07-31 18:00:00'),

(119, '全国大学生工程训练综合能力竞赛', '基于国内各高校综合工程训练教学平台，强调综合能力。', 1, '预热中', '{"level": "国家级", "category": "工程机械", "url": "http://www.gcxl.edu.cn/", "img": "https://dummyimage.com/200x200/e67e22/ffffff?text=Engineering"}', '2025-06-01 00:00:00', '2025-10-01 23:59:59', '2025-10-15 08:30:00', '2025-10-18 17:30:00'),

(120, '全国大学生金相技能大赛', '材料类专业规格最高、制度最健全、覆盖面最广的全国性大学生赛事。', 1, '报名中', '{"level": "省部级", "category": "理科/材料", "url": "http://www.jxds.net/", "img": "https://dummyimage.com/200x200/95a5a6/ffffff?text=Metal"}', NOW(), '2025-06-30 23:59:59', '2025-08-25 09:00:00', '2025-08-30 14:00:00'),

(121, '西门子杯中国智能制造挑战赛', '针对智能制造领域，涉及工业自动化、工业软件等方向。', 1, '报名中', '{"level": "国家级", "category": "机器人/电子", "url": "http://www.siemenscup-cimc.com.cn/", "img": "https://dummyimage.com/200x200/00cfc2/ffffff?text=Siemens"}', NOW(), '2025-05-31 23:59:59', '2025-07-20 08:00:00', '2025-07-25 18:00:00'),

(122, '华为ICT大赛', '全球性的ICT人才交流活动，包括云、网络、计算等赛道。', 1, '进行中', '{"level": "国际级", "category": "计算机/IT", "url": "https://e.huawei.com/cn/talent/ictalent/#/ict-contest", "img": "https://dummyimage.com/200x200/e74c3c/ffffff?text=Huawei"}', NOW(), '2025-11-30 23:59:59', '2025-10-01 09:00:00', '2025-12-15 18:00:00'),

(123, '全国大学生结构设计竞赛', '土木工程学科培养大学生创新精神、团队意识和实践能力的高水平学科竞赛。', 1, '预热中', '{"level": "国家级", "category": "建筑/土木", "url": "http://www.structurecontest.com/", "img": "https://dummyimage.com/200x200/34495e/ffffff?text=Structure"}', '2025-05-01 00:00:00', '2025-09-15 23:59:59', '2025-10-20 09:00:00', '2025-10-25 17:00:00'),

(124, '全国大学生化工设计竞赛', '国内化工类大学生的最高级别赛事，要求设计一座化工厂。', 1, '报名中', '{"level": "国家级", "category": "理科/化工", "url": "http://www.iche.zju.edu.un/", "img": "https://dummyimage.com/200x200/1abc9c/ffffff?text=Chemistry"}', NOW(), '2025-04-30 23:59:59', '2025-07-10 08:00:00', '2025-08-20 18:00:00'),

(125, '外研社·国才杯全国英语演讲大赛', '外语教学与研究出版社主办，最具影响力的英语演讲赛事。', 1, '报名中', '{"level": "国家级", "category": "语言文学", "url": "https://uchallenge.unipus.cn/", "img": "https://dummyimage.com/200x200/8e44ad/ffffff?text=Speech"}', NOW(), '2025-09-30 23:59:59', '2025-10-15 09:00:00', '2025-12-05 18:00:00'),

(126, '全国大学生市场调查与分析大赛', '提高大学生组织、策划、调查实施和数据处理与分析等专业实战能力。', 1, '预热中', '{"level": "国家级", "category": "金融经济", "url": "http://www.china-cssc.org/list-50-1.html", "img": "https://dummyimage.com/200x200/f39c12/ffffff?text=Market"}', '2025-09-01 00:00:00', '2025-11-30 23:59:59', '2026-03-01 09:00:00', '2026-05-30 18:00:00'),

(127, 'CFA协会全球投资分析大赛', '面向全球大学生的金融类竞赛，全英文分析上市公司。', 1, '进行中', '{"level": "国际级", "category": "金融经济", "url": "https://www.cfainstitute.org/en/societies/challenge", "img": "https://dummyimage.com/200x200/2980b9/ffffff?text=CFA"}', NOW(), '2025-11-15 23:59:59', '2025-10-01 09:00:00', '2026-02-28 17:00:00');
