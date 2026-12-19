package pl.mechanik.app

/**
 * Curated starter catalog for dependent vehicle pickers.
 * Starter catalog for choosing common European-market vehicles.
 * This is not an exhaustive OEM fitment database. Year ranges and engine
 * labels are indicative and must be confirmed by VIN or OEM documentation.
 */
internal data class VehicleModelOption(
    val model: String,
    val years: List<String>,
    val engines: List<String>
)

internal val vehicleCatalog: Map<String, List<VehicleModelOption>> = linkedMapOf(
    "Audi" to listOf(
        VehicleModelOption("A3", (1996..2026).map(Int::toString), listOf("1.6 benzyna", "1.8 T", "2.0 TFSI", "1.9 TDI", "2.0 TDI")),
        VehicleModelOption("A4", (1994..2026).map(Int::toString), listOf("1.8 T", "2.0 TFSI", "3.0 TFSI", "1.9 TDI", "2.0 TDI", "3.0 TDI")),
        VehicleModelOption("A6", (1994..2026).map(Int::toString), listOf("2.0 TFSI", "2.4", "2.8", "3.0 TFSI", "2.0 TDI", "3.0 TDI")),
        VehicleModelOption("Q5", (2008..2026).map(Int::toString), listOf("2.0 TFSI", "3.0 TFSI", "2.0 TDI", "3.0 TDI")),
        VehicleModelOption("Q7", (2005..2026).map(Int::toString), listOf("3.0 TFSI", "4.2 FSI", "3.0 TDI", "4.2 TDI"))
    ),
    "BMW" to listOf(
        VehicleModelOption("Seria 1", (2004..2026).map(Int::toString), listOf("116i", "118i", "120i", "118d", "120d")),
        VehicleModelOption("Seria 3", (1975..2026).map(Int::toString), listOf("318i", "320i", "325i", "330i", "318d", "320d", "330d")),
        VehicleModelOption("Seria 5", (1972..2026).map(Int::toString), listOf("520i", "523i", "530i", "540i", "520d", "530d")),
        VehicleModelOption("X1", (2009..2026).map(Int::toString), listOf("18i", "20i", "25i", "18d", "20d")),
        VehicleModelOption("X3", (2003..2026).map(Int::toString), listOf("20i", "28i", "30i", "20d", "30d"))
    ),
    "Citroën" to listOf(
        VehicleModelOption("C3", (2002..2026).map(Int::toString), listOf("1.2 PureTech", "1.4", "1.6", "1.4 HDi", "1.6 HDi")),
        VehicleModelOption("C4", (2004..2026).map(Int::toString), listOf("1.2 PureTech", "1.6 VTi", "1.6 THP", "1.6 HDi", "2.0 HDi")),
        VehicleModelOption("C5", (2001..2017).map(Int::toString), listOf("1.6 THP", "2.0", "2.0 HDi", "2.2 HDi", "3.0 HDi"))
    ),
    "Dacia" to listOf(
        VehicleModelOption("Duster", (2010..2026).map(Int::toString), listOf("1.0 TCe", "1.2 TCe", "1.3 TCe", "1.5 dCi", "1.6 SCe")),
        VehicleModelOption("Logan", (2004..2026).map(Int::toString), listOf("1.0 SCe", "1.0 TCe", "1.4 MPI", "1.5 dCi", "1.6 MPI")),
        VehicleModelOption("Sandero", (2008..2026).map(Int::toString), listOf("1.0 SCe", "1.0 TCe", "1.2 16V", "1.5 dCi", "1.6 MPI"))
    ),
    "Fiat" to listOf(
        VehicleModelOption("500", (2007..2026).map(Int::toString), listOf("1.2", "0.9 TwinAir", "1.0 Hybrid", "1.3 MultiJet")),
        VehicleModelOption("Panda", (1980..2026).map(Int::toString), listOf("1.0", "1.1", "1.2", "0.9 TwinAir", "1.3 MultiJet")),
        VehicleModelOption("Tipo", (1988..2026).map(Int::toString), listOf("1.4", "1.6", "1.4 T-Jet", "1.3 MultiJet", "1.6 MultiJet"))
    ),
    "Ford" to listOf(
        VehicleModelOption("Fiesta", (1976..2023).map(Int::toString), listOf("1.0 EcoBoost", "1.1", "1.25", "1.4 TDCi", "1.5 TDCi")),
        VehicleModelOption("Focus", (1998..2026).map(Int::toString), listOf("1.0 EcoBoost", "1.5 EcoBoost", "1.6", "1.6 TDCi", "1.5 EcoBlue", "2.0 TDCi")),
        VehicleModelOption("Mondeo", (1993..2022).map(Int::toString), listOf("1.5 EcoBoost", "2.0", "2.0 TDCi", "2.2 TDCi")),
        VehicleModelOption("Kuga", (2008..2026).map(Int::toString), listOf("1.5 EcoBoost", "2.0 EcoBoost", "1.5 TDCi", "2.0 TDCi", "2.5 Hybrid"))
    ),
    "Honda" to listOf(
        VehicleModelOption("Civic", (1972..2026).map(Int::toString), listOf("1.4", "1.5 VTEC Turbo", "1.6", "1.8 i-VTEC", "2.0 i-VTEC", "2.2 i-CTDi")),
        VehicleModelOption("CR-V", (1995..2026).map(Int::toString), listOf("1.5 VTEC Turbo", "2.0 i-VTEC", "2.2 i-CTDi", "2.0 Hybrid")),
        VehicleModelOption("Jazz", (2001..2026).map(Int::toString), listOf("1.2", "1.3 i-VTEC", "1.4", "1.5 i-VTEC"))
    ),
    "Hyundai" to listOf(
        VehicleModelOption("i20", (2008..2026).map(Int::toString), listOf("1.0 T-GDi", "1.2 MPI", "1.4 MPI", "1.1 CRDi", "1.4 CRDi")),
        VehicleModelOption("i30", (2007..2026).map(Int::toString), listOf("1.0 T-GDi", "1.4 MPI", "1.4 T-GDi", "1.6 GDI", "1.6 CRDi", "2.0 CRDi")),
        VehicleModelOption("Tucson", (2004..2026).map(Int::toString), listOf("1.6 GDI", "1.6 T-GDi", "2.0 MPI", "1.7 CRDi", "2.0 CRDi"))
    ),
    "Kia" to listOf(
        VehicleModelOption("Ceed", (2006..2026).map(Int::toString), listOf("1.0 T-GDi", "1.4 MPI", "1.4 T-GDi", "1.6 GDI", "1.6 CRDi")),
        VehicleModelOption("Sportage", (1993..2026).map(Int::toString), listOf("1.6 GDI", "1.6 T-GDi", "2.0 MPI", "1.7 CRDi", "2.0 CRDi")),
        VehicleModelOption("Rio", (2000..2023).map(Int::toString), listOf("1.2 MPI", "1.4 MPI", "1.0 T-GDi", "1.4 CRDi"))
    ),
    "Mazda" to listOf(
        VehicleModelOption("Mazda 2", (2003..2026).map(Int::toString), listOf("1.3", "1.5 Skyactiv-G", "1.4 MZ-CD", "1.6 MZ-CD")),
        VehicleModelOption("Mazda 3", (2003..2026).map(Int::toString), listOf("1.6", "2.0 Skyactiv-G", "2.0", "2.2 Skyactiv-D")),
        VehicleModelOption("Mazda 6", (2002..2026).map(Int::toString), listOf("1.8", "2.0", "2.5 Skyactiv-G", "2.2 Skyactiv-D", "2.0 MZR-CD"))
    ),
    "Mercedes-Benz" to listOf(
        VehicleModelOption("Klasa A", (1997..2026).map(Int::toString), listOf("A 160", "A 180", "A 200", "A 180 CDI", "A 200 CDI")),
        VehicleModelOption("Klasa C", (1993..2026).map(Int::toString), listOf("C 180", "C 200", "C 220 CDI", "C 250", "C 300")),
        VehicleModelOption("Klasa E", (1993..2026).map(Int::toString), listOf("E 200", "E 220 CDI", "E 250", "E 300", "E 350"))
    ),
    "Nissan" to listOf(
        VehicleModelOption("Qashqai", (2006..2026).map(Int::toString), listOf("1.2 DIG-T", "1.3 DIG-T", "1.6", "1.5 dCi", "1.6 dCi")),
        VehicleModelOption("Juke", (2010..2026).map(Int::toString), listOf("1.0 DIG-T", "1.2 DIG-T", "1.6", "1.5 dCi")),
        VehicleModelOption("Micra", (1982..2022).map(Int::toString), listOf("0.9 IG-T", "1.0", "1.2", "1.5 dCi"))
    ),
    "Opel" to listOf(
        VehicleModelOption("Astra", (1991..2026).map(Int::toString), listOf("1.0 Turbo", "1.2 Turbo", "1.4", "1.6", "1.7 CDTI", "1.6 CDTI", "2.0 CDTI")),
        VehicleModelOption("Corsa", (1982..2026).map(Int::toString), listOf("1.0", "1.2", "1.4", "1.0 Turbo", "1.3 CDTI", "1.5 Diesel")),
        VehicleModelOption("Insignia", (2008..2022).map(Int::toString), listOf("1.5 Turbo", "1.6 Turbo", "2.0 Turbo", "2.0 CDTI"))
    ),
    "Peugeot" to listOf(
        VehicleModelOption("208", (2012..2026).map(Int::toString), listOf("1.2 PureTech", "1.4 VTi", "1.6 VTi", "1.4 HDi", "1.6 BlueHDi")),
        VehicleModelOption("308", (2007..2026).map(Int::toString), listOf("1.2 PureTech", "1.6 VTi", "1.6 THP", "1.6 HDi", "2.0 BlueHDi")),
        VehicleModelOption("3008", (2009..2026).map(Int::toString), listOf("1.2 PureTech", "1.6 THP", "1.5 BlueHDi", "2.0 BlueHDi"))
    ),
    "Renault" to listOf(
        VehicleModelOption("Clio", (1990..2026).map(Int::toString), listOf("0.9 TCe", "1.0 TCe", "1.2", "1.5 dCi", "1.6")),
        VehicleModelOption("Megane", (1995..2026).map(Int::toString), listOf("1.2 TCe", "1.3 TCe", "1.6", "1.5 dCi", "1.6 dCi")),
        VehicleModelOption("Captur", (2013..2026).map(Int::toString), listOf("0.9 TCe", "1.0 TCe", "1.3 TCe", "1.5 dCi", "1.6 E-Tech"))
    ),
    "Škoda" to listOf(
        VehicleModelOption("Fabia", (1999..2026).map(Int::toString), listOf("1.0 MPI", "1.0 TSI", "1.2 HTP", "1.4 TDI", "1.6 TDI")),
        VehicleModelOption("Octavia", (1996..2026).map(Int::toString), listOf("1.0 TSI", "1.4 TSI", "1.5 TSI", "1.6 MPI", "1.6 TDI", "2.0 TDI")),
        VehicleModelOption("Superb", (2001..2026).map(Int::toString), listOf("1.4 TSI", "1.5 TSI", "1.8 TSI", "2.0 TSI", "2.0 TDI"))
    ),
    "Toyota" to listOf(
        VehicleModelOption("Auris", (2006..2018).map(Int::toString), listOf("1.33 VVT-i", "1.6 Valvematic", "1.4 D-4D", "1.6 D-4D", "1.8 Hybrid")),
        VehicleModelOption("Avensis", (1997..2018).map(Int::toString), listOf("1.6 VVT-i", "1.8 Valvematic", "2.0 Valvematic", "2.0 D-4D", "2.2 D-CAT")),
        VehicleModelOption("Corolla", (1966..2026).map(Int::toString), listOf("1.4 VVT-i", "1.6 Valvematic", "1.8 Hybrid", "2.0 Hybrid", "1.4 D-4D")),
        VehicleModelOption("Yaris", (1999..2026).map(Int::toString), listOf("1.0 VVT-i", "1.3 VVT-i", "1.5 Hybrid", "1.4 D-4D"))
    ),
    "Volkswagen" to listOf(
        VehicleModelOption("Golf", (1974..2026).map(Int::toString), listOf("1.0 TSI", "1.2 TSI", "1.4 TSI", "1.6 MPI", "1.6 TDI", "2.0 TDI", "2.0 TSI")),
        VehicleModelOption("Passat", (1973..2026).map(Int::toString), listOf("1.4 TSI", "1.8 TSI", "2.0 TSI", "1.6 TDI", "2.0 TDI")),
        VehicleModelOption("Polo", (1975..2026).map(Int::toString), listOf("1.0 MPI", "1.0 TSI", "1.2 TSI", "1.4 TDI", "1.6 TDI")),
        VehicleModelOption("Tiguan", (2007..2026).map(Int::toString), listOf("1.4 TSI", "1.5 TSI", "2.0 TSI", "2.0 TDI"))
    ),
    "Volvo" to listOf(
        VehicleModelOption("V40", (1995..2019).map(Int::toString), listOf("1.6", "2.0", "1.6 D", "2.0 D", "D2", "D3")),
        VehicleModelOption("V60", (2010..2026).map(Int::toString), listOf("T4", "T5", "T6", "D3", "D4", "D5", "B4")),
        VehicleModelOption("XC60", (2008..2026).map(Int::toString), listOf("T5", "T6", "T8", "D3", "D4", "D5", "B4"))
    )
)
