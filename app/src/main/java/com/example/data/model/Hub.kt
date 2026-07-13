package com.example.data.model

data class Hub(
    val id: String,
    val name: String,
    val region: String,
    val address: String,
    val contact: String,
    val email: String,
    val workingHours: String,
    val latitude: Float,
    val longitude: Float
) {
    companion object {
        val TAMIL_NADU_HUBS = listOf(
            Hub(
                id = "CHN_01",
                name = "Chennai North Hub",
                region = "Chennai (Poonamallee)",
                address = "No. 12, Poonamallee High Road, Koyambedu, Chennai - 600107",
                contact = "+91 44 2479 1101",
                email = "chennai.hub@tnparcel.in",
                workingHours = "24 Hours (7 Days a week)",
                latitude = 13.0732f,
                longitude = 80.2081f
            ),
            Hub(
                id = "CBE_02",
                name = "Coimbatore West Hub",
                region = "Coimbatore (Gandhipuram)",
                address = "No. 45, Avinashi Road, Gandhipuram, Coimbatore - 641012",
                contact = "+91 422 2523 2202",
                email = "coimbatore.hub@tnparcel.in",
                workingHours = "06:00 AM - 11:00 PM",
                latitude = 11.0168f,
                longitude = 76.9558f
            ),
            Hub(
                id = "MDU_03",
                name = "Madurai South Hub",
                region = "Madurai (Mattuthavani)",
                address = "No. 78, Mattuthavani Main Road, Madurai - 625007",
                contact = "+91 452 2588 3303",
                email = "madurai.hub@tnparcel.in",
                workingHours = "06:00 AM - 11:00 PM",
                latitude = 9.9252f,
                longitude = 78.1198f
            ),
            Hub(
                id = "TRY_04",
                name = "Trichy Central Hub",
                region = "Trichy (Cantonment)",
                address = "No. 34, Cantonment Area, Central Bus Stand, Trichy - 620001",
                contact = "+91 431 2411 4404",
                email = "trichy.hub@tnparcel.in",
                workingHours = "24 Hours (7 Days a week)",
                latitude = 10.7905f,
                longitude = 78.7047f
            ),
            Hub(
                id = "SLM_05",
                name = "Salem North-West Hub",
                region = "Salem (Meyyanur)",
                address = "No. 56, Junction Road, Meyyanur, Salem - 636004",
                contact = "+91 427 2334 5505",
                email = "salem.hub@tnparcel.in",
                workingHours = "07:00 AM - 10:00 PM",
                latitude = 11.6643f,
                longitude = 78.1460f
            ),
            Hub(
                id = "TNV_06",
                name = "Tirunelveli Deep South Hub",
                region = "Tirunelveli (Vannarpettai)",
                address = "No. 89, Vannarpettai, Tirunelveli - 627003",
                contact = "+91 462 2501 6606",
                email = "tirunelveli.hub@tnparcel.in",
                workingHours = "08:00 AM - 09:00 PM",
                latitude = 8.7139f,
                longitude = 77.7567f
            ),
            Hub(
                id = "VLR_07",
                name = "Vellore Northern Hub",
                region = "Vellore (Katpadi)",
                address = "No. 23, Katpadi Road, Vellore - 632004",
                contact = "+91 416 2244 7707",
                email = "vellore.hub@tnparcel.in",
                workingHours = "08:00 AM - 09:00 PM",
                latitude = 12.9165f,
                longitude = 79.1325f
            ),
            Hub(
                id = "TUT_08",
                name = "Tuticorin Coastal Hub",
                region = "Tuticorin (Beach Road)",
                address = "No. 67, Beach Road, Tuticorin - 628001",
                contact = "+91 461 2322 8808",
                email = "tuticorin.hub@tnparcel.in",
                workingHours = "08:00 AM - 08:00 PM",
                latitude = 8.7642f,
                longitude = 78.1348f
            )
        )
    }
}
