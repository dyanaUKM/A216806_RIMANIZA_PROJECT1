package com.example.a216806_rimaniza_project1

// Senarai artikel dan ID gambar drawable untuk setiap artikel.

// Each card opens a topic with several short articles.


// 12 artikel ini akan muncul ikut kategori pada Home.
// Pastikan semua nama R.drawable.article_xxx ada dalam res/drawable.
val pregnancyArticles = listOf(
    PregnancyArticle("baby", "baby", "Your baby: week by week", "Your baby's development changes throughout pregnancy. Early stages involve the formation of major body structures. Later, your baby continues to grow and develop movement patterns. Every pregnancy is different.", R.drawable.article_baby),
    PregnancyArticle("baby_growth", "baby", "How your baby grows", "Growth happens gradually across pregnancy. Antenatal appointments and scans can help your maternity team check development. Avoid comparing your pregnancy with another person's timeline.", R.drawable.article_growth),
    PregnancyArticle("baby_movement", "baby", "Getting to know baby's movements", "As pregnancy progresses, you may notice movements. Learn your baby's usual movement pattern and contact your maternity unit promptly if movements become reduced or change. Do not use a kick counter as reassurance.", R.drawable.article_movement),
    PregnancyArticle("mother", "mother", "All about you", "Pregnancy can change your energy, sleep, appetite and emotions. Rest when you need to, drink water regularly and discuss worrying symptoms with your healthcare professional.", R.drawable.article_mother),
    PregnancyArticle("self_care", "mother", "Simple self-care ideas", "Make time for rest and support. Gentle activity may be helpful when suitable for you. If something feels unusual or concerning, ask your maternity care team rather than relying on an app.", R.drawable.article_selfcare),
    PregnancyArticle("appointments", "mother", "Preparing for antenatal visits", "Write down your questions, bring relevant maternity records and share any symptoms or concerns. Your care team can advise on screenings and appointments appropriate for your pregnancy.", R.drawable.article_appointments),
    PregnancyArticle("nutrition", "nutrition", "Nutrition advice", "Try to include a variety of vegetables, fruit, whole grains and protein foods. Your nutrition needs may vary. Follow professional advice on supplements and food safety during pregnancy.", R.drawable.article_nutrition),
    PregnancyArticle("hydration", "nutrition", "Staying hydrated", "Drink fluids regularly and adjust for heat, activity and your healthcare team's advice. If you cannot keep fluids down, seek medical advice.", R.drawable.article_water),
    PregnancyArticle("food_safety", "nutrition", "Food safety basics", "Wash produce, cook foods thoroughly when required, and follow local pregnancy food-safety guidance. Ask your healthcare professional if you are unsure about specific foods.", R.drawable.article_food),
    PregnancyArticle("tips", "tips", "Tips for your term", "Keep your appointments, ask questions and plan practical support. Pregnancy experiences differ, so use professional advice for decisions about your care.", R.drawable.article_tips),
    PregnancyArticle("hospital_bag", "tips", "Planning your hospital bag", "Prepare essentials such as identification, maternity records, comfortable clothes and baby items. Check with your hospital for their recommended packing list.", R.drawable.article_bag),
    PregnancyArticle("support", "tips", "Building your support plan", "Think about who can help with transport, appointments, meals or rest. Save important contact numbers and discuss your preferences with your maternity team.", R.drawable.article_support)
)
