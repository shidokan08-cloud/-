package com.example.data

import android.util.Log

object DatabaseSeed {
    suspend fun seedDatabase(dao: ChannelDao) {
        if (dao.getChannelsCount() > 0) {
            Log.d("DatabaseSeed", "Database is already seeded.")
            return
        }

        Log.d("DatabaseSeed", "Seeding database with default satellites, categories, and channels...")

        // 1. Insert Categories
        val categories = listOf(
            Category(1, "الأخبار", "News", "tv"),
            Category(2, "الرياضة", "Sports", "sports_soccer"),
            Category(3, "الأفلام والمسلسلات", "Movies & Drama", "movie"),
            Category(4, "الأطفال", "Kids", "child_care"),
            Category(5, "الدينية", "Religious", "menu_book"),
            Category(6, "الترفيه والمنوعات", "Entertainment", "star")
        )
        categories.forEach { dao.insertCategory(it) }

        // 2. Insert Satellites
        val satellites = listOf(
            Satellite(1, "نايل سات (Nilesat 7.0° W)", "7.0° W"),
            Satellite(2, "هوت بيرد الأوروبي (Hotbird 13.0° E)", "13.0° E"),
            Satellite(3, "أسترا (Astra 19.2° E)", "19.2° E")
        )
        satellites.forEach { dao.insertSatellite(it) }

        // 3. Define Channels and Frequencies
        // We will insert each channel, get its auto-generated ID, then insert corresponding frequencies.
        
        // News Category (1)
        val channelsNews = listOf(
            ChannelData(
                channel = Channel(
                    nameAr = "قناة الجزيرة الإخبارية",
                    nameEn = "Al Jazeera Arabic",
                    logoUrl = "https://images.unsplash.com/photo-1618519764620-7403abdbfee9?w=100&q=80", // Placeholder or direct URL representational
                    categoryId = 1,
                    countryAr = "قطر",
                    countryEn = "Qatar",
                    streamUrl = "https://live-amf.getaj.net/Channel/ALJAZEERA/Arabic/index.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "10971", polarization = "V", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة"),
                    Frequency(satelliteId = 2, frequencyValue = "12111", polarization = "V", symbolRate = "27500", fec = "3/4", quality = "SD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "العربية الإخبارية",
                    nameEn = "Al Arabiya",
                    logoUrl = "https://images.unsplash.com/photo-1588681664899-f142ff2bac99?w=100&q=80",
                    categoryId = 1,
                    countryAr = "السعودية",
                    countryEn = "Saudi Arabia",
                    streamUrl = "https://alarabiya.live/mbctest/alarabiyastream/index.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11747", polarization = "V", symbolRate = "27500", fec = "5/6", quality = "HD", encryption = "مفتوحة"),
                    Frequency(satelliteId = 2, frequencyValue = "11747", polarization = "V", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "سكاي نيوز عربية",
                    nameEn = "Sky News Arabia",
                    logoUrl = "https://images.unsplash.com/photo-1546422401-68b415cbf8de?w=100&q=80",
                    categoryId = 1,
                    countryAr = "الإمارات",
                    countryEn = "UAE",
                    streamUrl = "https://live.skynewsarabia.com/hls/sna.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11977", polarization = "V", symbolRate = "27500", fec = "5/6", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "روسيا اليوم (RT)",
                    nameEn = "RT Arabic",
                    logoUrl = "https://images.unsplash.com/photo-1504711434969-e33886168f5c?w=100&q=80",
                    categoryId = 1,
                    countryAr = "روسيا",
                    countryEn = "Russia",
                    streamUrl = "https://rt-arab.akamaized.net/hls/ar/rt_ar/index.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "10892", polarization = "H", symbolRate = "27500", fec = "5/6", quality = "SD", encryption = "مفتوحة"),
                    Frequency(satelliteId = 2, frequencyValue = "12015", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "فرانس 24 عربي",
                    nameEn = "France 24 Arabic",
                    logoUrl = "https://images.unsplash.com/photo-1508921912186-1d1a45ebb3c1?w=100&q=80",
                    categoryId = 1,
                    countryAr = "فرنسا",
                    countryEn = "France",
                    streamUrl = "https://static.france24.com/live/F24_AR_GP_LS/HLS-TS/F24_AR_GP_LS.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11564", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة"),
                    Frequency(satelliteId = 2, frequencyValue = "11565", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "SD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "الجزيرة مباشر",
                    nameEn = "Al Jazeera Mubasher",
                    logoUrl = "https://images.unsplash.com/photo-1526470608268-f674ce90ebd4?w=100&q=80",
                    categoryId = 1,
                    countryAr = "قطر",
                    countryEn = "Qatar",
                    streamUrl = "https://live-amf.getaj.net/Channel/ALJAZEERA_MUBASHER/Arabic/index.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "10921", polarization = "V", symbolRate = "27500", fec = "5/6", quality = "HD", encryption = "مفتوحة")
                )
            )
        )

        // Sports Category (2)
        val channelsSports = listOf(
            ChannelData(
                channel = Channel(
                    nameAr = "بي إن سبورت الإخبارية",
                    nameEn = "beIN Sports News",
                    logoUrl = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?w=100&q=80",
                    categoryId = 2,
                    countryAr = "قطر",
                    countryEn = "Qatar",
                    streamUrl = "https://live.beinsports.com/news/index.m3u8" // Live or dummy/standard test streams
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11054", polarization = "H", symbolRate = "27500", fec = "2/3", quality = "HD", encryption = "مفتوحة"),
                    Frequency(satelliteId = 2, frequencyValue = "11013", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "SD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "الكأس مباشر",
                    nameEn = "Alkass Sports",
                    logoUrl = "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?w=100&q=80",
                    categoryId = 2,
                    countryAr = "قطر",
                    countryEn = "Qatar",
                    streamUrl = "http://alkass.fast-metrico.com/live/alkass_one.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11919", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "أون تايم سبورت 1",
                    nameEn = "OnTime Sports 1",
                    logoUrl = "https://images.unsplash.com/photo-1517649763962-0c623066013b?w=100&q=80",
                    categoryId = 2,
                    countryAr = "مصر",
                    countryEn = "Egypt",
                    streamUrl = "https://ontime.test-stream.m3u8" // Representative live link or fallback HLS
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11861", polarization = "V", symbolRate = "27500", fec = "5/6", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "ياس الرياضية",
                    nameEn = "YAS Sports",
                    logoUrl = "https://images.unsplash.com/photo-1540747737956-37872604fdd1?w=100&q=80",
                    categoryId = 2,
                    countryAr = "الإمارات",
                    countryEn = "UAE",
                    streamUrl = "https://yas.live-stream.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11823", polarization = "V", symbolRate = "27500", fec = "3/4", quality = "SD", encryption = "مفتوحة")
                )
            )
        )

        // Movies & Drama Category (3)
        val channelsMovies = listOf(
            ChannelData(
                channel = Channel(
                    nameAr = "تلفزيون MBC 1",
                    nameEn = "MBC 1",
                    logoUrl = "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?w=100&q=80",
                    categoryId = 3,
                    countryAr = "السعودية",
                    countryEn = "Saudi Arabia",
                    streamUrl = "" // Frequencies only, HLS if available
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11470", polarization = "V", symbolRate = "27500", fec = "5/6", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "روتانا سينما",
                    nameEn = "Rotana Cinema",
                    logoUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=100&q=80",
                    categoryId = 3,
                    countryAr = "مصر",
                    countryEn = "Egypt",
                    streamUrl = ""
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11296", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "SD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "قناة إم بي سي هوليوود",
                    nameEn = "MBC Action",
                    logoUrl = "https://images.unsplash.com/photo-1478720568477-152d9b164e26?w=100&q=80",
                    categoryId = 3,
                    countryAr = "السعودية",
                    countryEn = "Saudi Arabia",
                    streamUrl = ""
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11470", polarization = "V", symbolRate = "27500", fec = "3/4", quality = "SD", encryption = "مفتوحة")
                )
            )
        )

        // Kids (Category 4)
        val channelsKids = listOf(
            ChannelData(
                channel = Channel(
                    nameAr = "قناة سبيستون للأطفال",
                    nameEn = "Spacetoon",
                    logoUrl = "https://images.unsplash.com/photo-1608889175123-8ec330b86f84?w=100&q=80",
                    categoryId = 4,
                    countryAr = "سوريا",
                    countryEn = "Syria",
                    streamUrl = ""
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11785", polarization = "V", symbolRate = "27500", fec = "5/6", quality = "SD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "قناة ماجد للأطفال",
                    nameEn = "Majid Kid Channel",
                    logoUrl = "https://images.unsplash.com/photo-1533035353720-f1c6a75cd8ab?w=100&q=80",
                    categoryId = 4,
                    countryAr = "الإمارات",
                    countryEn = "UAE",
                    streamUrl = ""
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11526", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "إم بي سي 3 للأطفال",
                    nameEn = "MBC 3",
                    logoUrl = "https://images.unsplash.com/photo-1515488042361-404e9250afef?w=100&q=80",
                    categoryId = 4,
                    countryAr = "السعودية",
                    countryEn = "Saudi Arabia",
                    streamUrl = ""
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11470", polarization = "V", symbolRate = "27500", fec = "3/4", quality = "SD", encryption = "مفتوحة")
                )
            )
        )

        // Religious (5)
        val channelsReligious = listOf(
            ChannelData(
                channel = Channel(
                    nameAr = "قناة السعودية قرآن كريم HD",
                    nameEn = "Saudi Quran HD",
                    logoUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=100&q=80",
                    categoryId = 5,
                    countryAr = "السعودية",
                    countryEn = "Saudi Arabia",
                    streamUrl = "https://win.holol.com/live/quran/playlist.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "12149", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة"),
                    Frequency(satelliteId = 2, frequencyValue = "12149", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "السعودية سنة نبوية HD",
                    nameEn = "Saudi Sunnah HD",
                    logoUrl = "https://images.unsplash.com/photo-1564507592333-c60657eea523?w=100&q=80",
                    categoryId = 5,
                    countryAr = "السعودية",
                    countryEn = "Saudi Arabia",
                    streamUrl = "https://win.holol.com/live/sunnah/playlist.m3u8"
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "12149", polarization = "H", symbolRate = "27500", fec = "3/4", quality = "HD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "قناة المجد للقرآن الكريم",
                    nameEn = "Al Majd Holy Quran",
                    logoUrl = "https://images.unsplash.com/photo-1597935258735-e2540fcd35f6?w=100&q=80",
                    categoryId = 5,
                    countryAr = "مصر",
                    countryEn = "Egypt",
                    streamUrl = ""
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11137", polarization = "H", symbolRate = "27500", fec = "5/6", quality = "SD", encryption = "مفتوحة")
                )
            )
        )

        // Entertainment (6)
        val channelsEnt = listOf(
            ChannelData(
                channel = Channel(
                    nameAr = "قناة CBC المصرية",
                    nameEn = "CBC Egypt",
                    logoUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=100&q=80",
                    categoryId = 6,
                    countryAr = "مصر",
                    countryEn = "Egypt",
                    streamUrl = ""
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "11785", polarization = "V", symbolRate = "27500", fec = "5/6", quality = "SD", encryption = "مفتوحة")
                )
            ),
            ChannelData(
                channel = Channel(
                    nameAr = "قناة dmc الرسمية",
                    nameEn = "DMC Egypt",
                    logoUrl = "https://images.unsplash.com/photo-1598257006458-087169a1f08d?w=100&q=80",
                    categoryId = 6,
                    countryAr = "مصر",
                    countryEn = "Egypt",
                    streamUrl = ""
                ),
                frequencies = listOf(
                    Frequency(satelliteId = 1, frequencyValue = "12092", polarization = "V", symbolRate = "27500", fec = "5/6", quality = "SD", encryption = "مفتوحة")
                )
            )
        )

        // Insert All ChannelData helper list
        val allChannelsData = channelsNews + channelsSports + channelsMovies + channelsKids + channelsReligious + channelsEnt

        for (data in allChannelsData) {
            val generatedChannelId = dao.insertChannel(data.channel)
            // Save frequencies with matched channel ID
            data.frequencies.forEach { freq ->
                dao.insertFrequency(
                    freq.copy(channelId = generatedChannelId.toInt())
                )
            }
        }

        Log.d("DatabaseSeed", "Seeding completed successfully!")
    }

    private data class ChannelData(
        val channel: Channel,
        val frequencies: List<Frequency>
    )
}
