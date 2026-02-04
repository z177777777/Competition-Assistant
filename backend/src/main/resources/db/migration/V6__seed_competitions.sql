-- Seed initial competitions data to match frontend mock data
-- This ensures 'Delete' and 'Update' operations work immediately for demo purposes

INSERT INTO competitions (id, title, summary, organizer_id, status, tags, registration_start, registration_end) VALUES
(101, '2025 ACM国际大学生程序设计竞赛', '全球最具影响力的大学生程序设计竞赛，由于其含金量高，被誉为IT行业的“奥林匹克”。', 1, '报名中', '{"level": "国际级", "category": "计算机/IT", "url": "https://icpc.global/", "img": "https://dummyimage.com/200x200/c0392b/ffffff?text=ICPC"}', NOW(), '2025-05-20 23:59:59'),
(102, '全国大学生数学建模竞赛', '培养学生解决实际问题的能力，全国规模最大的基础学科竞赛之一。', 1, '预热中', '{"level": "国家级", "category": "数学建模", "url": "http://www.mcm.edu.cn/", "img": "https://dummyimage.com/200x200/7f8c8d/ffffff?text=Math+Model"}', NOW(), '2025-09-01 23:59:59'),
(103, '“互联网+”大学生创新创业大赛', '深化高等教育综合改革，激发大学生的创造力，培养造就“大众创业、万众创新”的生力军。', 1, '报名中', '{"level": "国家级", "category": "创业商业", "url": "https://cy.ncss.cn/", "img": "https://dummyimage.com/200x200/f39c12/ffffff?text=Internet+"}', NOW(), '2025-08-15 23:59:59'),
(104, '中国软件杯大学生软件设计大赛', '致力于推动软件产业发展，培养和发拔高端软件人才，是国内软件行业最高规格赛事之一。', 1, '报名中', '{"level": "国家级", "category": "软件开发", "url": "http://www.cnsoftbei.com/", "img": "https://dummyimage.com/200x200/8e44ad/ffffff?text=SoftBei"}', NOW(), '2025-06-15 23:59:59'),
(105, '微信小程序应用开发赛', '鼓励大学生通过微信小程序平台进行创新开发，解决实际问题，挖掘商业价值。', 1, '报名中', '{"level": "省部级", "category": "移动开发", "url": "https://developers.weixin.qq.com/community/competition", "img": "https://dummyimage.com/200x200/2ecc71/ffffff?text=WeChat"}', NOW(), '2025-05-30 23:59:59');
