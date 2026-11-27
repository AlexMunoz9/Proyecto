package com.example.demo.util;

import java.util.List;
import java.util.Map;

public class PlanEstudios {

    // Carreras disponibles

    private static final List<String> CARRERAS = List.of(
            "Ingeniería en Sistemas",
            "Ingeniería Civil",
            "Ingeniería Industrial",
            "Arquitectura"
    );

    // Pensum de Ingeniería en Sistemas

    private static final Map<Integer, List<String>> SISTEMAS =
            Map.of(
                    1, List.of(
                            "Proyección e integración universitaria",
                            "Comunicación y lenguaje I",
                            "Introducción a las TIC",
                            "A1 Communicative English",
                            "Matemática básica",
                            "Introducción a la programación",
                            "Identidad nacional y orgullo patrio",
                            "Electiva actividades de facultad"
                    ),

                    2, List.of(
                            "Análisis y diseño de sistemas",
                            "Programación estructurada",
                            "Cálculo I",
                            "A2 Communicative English",
                            "Plataformas de colaboración digital",
                            "Comunicación y lenguaje II",
                            "Fundamentos de robótica",
                            "Historia e identidad nacional"
                    ),

                    3, List.of(
                            "Base de datos I",
                            "Metodología de la investigación",
                            "A2+ Communicative English",
                            "Cálculo II",
                            "Estadística I",
                            "Programación orientada a objetos",
                            "Tecnología de redes I"
                    ),

                    4, List.of(
                            "Álgebra lineal",
                            "Tecnología de redes II",
                            "Programación de aplicaciones de escritorio",
                            "Administración de bases de datos",
                            "B1 Communicative English",
                            "Educación ambiental"
                    ),

                    5, List.of(
                            "Física aplicada",
                            "B1+ Communicative English",
                            "Desarrollo de aplicaciones móviles I",
                            "Desarrollo web frontend",
                            "Desarrollo de aplicaciones multimedia I",
                            "Administración de servidores",
                            "Ingeniería de software I"
                    ),

                    6, List.of(
                            "Desarrollo de aplicaciones móviles II",
                            "Desarrollo de aplicaciones multimedia II",
                            "Ingeniería de software II",
                            "B2 Communicative English",
                            "Desarrollo web backend"
                    ),

                    7, List.of(
                            "Planificación y organización informática",
                            "Fundamentos de inteligencia artificial",
                            "Seguridad y legislación informática",
                            "Integración de tecnologías y plataformas",
                            "Sistemas distribuidos"
                    ),

                    8, List.of(
                            "Machine Learning",
                            "Negocio electrónico",
                            "Auditoría informática",
                            "Soluciones de inteligencia de negocios",
                            "Gestión de servicios de TI"
                    ),

                    9, List.of(
                            "Redes neuronales",
                            "Gestión de proyectos tecnológicos",
                            "Prácticas profesionales I",
                            "Ingeniería de procesos de negocio",
                            "Emprendedores"
                    ),

                    10, List.of(
                            "Culminación de estudios",
                            "Automatización inteligente y minería de datos",
                            "Prácticas profesionales II"
                    )
            );

    // Pensum de Ingeniería Civil

    private static final Map<Integer, List<String>> CIVIL =
            Map.of(
                    1, List.of(
                            "Matemática Básica",
                            "Dibujo Técnico para Ingeniería Civil",
                            "A1 Communicative English",
                            "Comunicación y Lenguaje I",
                            "Proyección e Integración Universitaria",
                            "Multiculturalidad",
                            "Identidad Nacional y Orgullo Patrio",
                            "Educación Ambiental"
                    ),

                    2, List.of(
                            "Cálculo I",
                            "Principios de Ingeniería Civil",
                            "Física I",
                            "Geometría Descriptiva I",
                            "A2 Communicative English",
                            "Comunicación y Lenguaje II",
                            "Historia e Identidad Nacional"
                    ),

                    3, List.of(
                            "Lógica Estructural",
                            "Cálculo II",
                            "Física II",
                            "Dibujo Asistido por Computadoras",
                            "A2+ Communicative English",
                            "Topografía Básica"
                    ),

                    4, List.of(
                            "Estadística I",
                            "Mecánica de Suelos",
                            "Análisis Vectorial",
                            "Geodesia",
                            "B1 Communicative English",
                            "Estática Aplicada",
                            "Topografía Aplicada"
                    ),

                    5, List.of(
                            "Geotecnia",
                            "Ecuaciones Diferenciales Ordinarias",
                            "B1+ Communicative English",
                            "Materiales de Construcción",
                            "Mecánica de Materiales",
                            "Sistemas y Equipos de Construcción",
                            "Ingeniería de Tránsito"
                    ),

                    6, List.of(
                            "Dinámica Aplicada",
                            "Metodología de la Investigación",
                            "Instalaciones en Edificaciones",
                            "B2 Communicative English",
                            "Análisis Estructural I",
                            "Planificación del Transporte",
                            "Hidrología"
                    ),

                    7, List.of(
                            "Ingeniería Económica",
                            "Análisis Estructural II",
                            "Diseño Estructural de Madera y Acero",
                            "Diseño Geométrico de Vías",
                            "Innovación Abierta",
                            "Mecánica de Fluidos I"
                    ),

                    8, List.of(
                            "Costos y Presupuesto",
                            "Diseño de Concreto I",
                            "Diseño de Mampostería",
                            "Diseño de Pavimentos",
                            "Hidráulica Aplicada",
                            "Prácticas Profesionales I"
                    ),

                    9, List.of(
                            "Diseño de Concreto II",
                            "Planificación y Control de Proyectos",
                            "Ingeniería Sanitaria",
                            "Emprendedores",
                            "Prácticas Profesionales II"
                    ),

                    10, List.of(
                            "Sistemas de Gestión Ambiental",
                            "Ingeniería Sismorresistente",
                            "Formas de Culminación de Estudios"
                    )
            );

    // Pensum de Ingeniería Industrial

    private static final Map<Integer, List<String>> INDUSTRIAL =
            Map.of(
                    1, List.of(
                            "Matemática Básica",
                            "Comunicación y Lenguaje I",
                            "A1 Communicative English",
                            "Introducción a la Ingeniería Industrial",
                            "Química",
                            "Electiva Deporte",
                            "Electiva Cultura",
                            "Electiva Proyección Social I",
                            "Identidad Nacional y Orgullo Patrio",
                            "Electiva I"
                    ),

                    2, List.of(
                            "Electiva Proyección Social II",
                            "Cálculo I",
                            "Comunicación y Lenguaje II",
                            "A2 Communicative English",
                            "Contabilidad I",
                            "Electiva II",
                            "Historia e Identidad Nacional",
                            "Ecología y Desarrollo Sostenible"
                    ),

                    3, List.of(
                            "Estadística I",
                            "A2+ Communicative English",
                            "Estudio del Trabajo",
                            "Cálculo II",
                            "Contabilidad de Costos",
                            "Electiva III"
                    ),

                    4, List.of(
                            "Ecuaciones Diferenciales Ordinarias",
                            "Finanzas",
                            "Estadística II",
                            "Gestión de Recursos Humanos",
                            "B1 Communicative English",
                            "Electiva Actividades de Facultad",
                            "Física I"
                    ),

                    5, List.of(
                            "Metodología de la Investigación",
                            "Control Estadístico de la Calidad",
                            "Ingeniería Económica",
                            "Electiva IV",
                            "B1+ Communicative English",
                            "Responsabilidad Social"
                    ),

                    6, List.of(
                            "B2 Communicative English",
                            "Gestión de la Calidad",
                            "Física II",
                            "Diseño de Sistemas de Producción",
                            "Investigación de Operaciones I",
                            "Estrategia Empresarial"
                    ),

                    7, List.of(
                            "Investigación de Operaciones II",
                            "Emprendedores",
                            "Procesos de Manufactura",
                            "Instalaciones Eléctricas",
                            "Mecánica de Fluidos I"
                    ),

                    8, List.of(
                            "Máquinas Industriales",
                            "Planeamiento y Control de la Producción",
                            "Seguridad e Higiene Ocupacional",
                            "Termodinámica",
                            "Prácticas Profesionales I",
                            "Diseño y Presupuesto de Proyectos"
                    ),

                    9, List.of(
                            "Logística y Manejo de Materiales",
                            "Producción más Limpia",
                            "Energías Renovables",
                            "Prácticas Profesionales II",
                            "Simulación de Procesos",
                            "Gerencia de Proyecto"
                    ),

                    10, List.of(
                            "Electiva Culminación de Estudios"
                    )
            );

    // Pensum de Arquitectura

    private static final Map<Integer, List<String>> ARQUITECTURA =
            Map.of(
                    1, List.of(
                            "Comunicación y Lenguaje I",
                            "Electiva Proyección Social I",
                            "Electiva Deporte",
                            "Electiva Cultura",
                            "Electiva Proyección Social II",
                            "A1 Communicative English",
                            "Dibujo Técnico",
                            "Matemática Básica",
                            "Diseño Arquitectónico I",
                            "Lógica Estructural",
                            "Geología",
                            "Electiva Actividad de Facultad",
                            "Identidad Nacional y Orgullo Patrio"
                    ),

                    2, List.of(
                            "Introducción a la Historia y Teoría de la Arquitectura",
                            "Geometría Descriptiva I",
                            "Comunicación y Lenguaje II",
                            "A2 Communicative English",
                            "Cálculo I",
                            "Diseño Arquitectónico II",
                            "Taller Digital Arquitectónico I",
                            "Historia e Identidad Nacional"
                    ),

                    3, List.of(
                            "A2+ Communicative English",
                            "Taller Digital Arquitectónico II",
                            "Diseño Arquitectónico III",
                            "Topografía",
                            "Estadística I",
                            "Física I",
                            "Historia y Teoría de la Arquitectura I"
                    ),

                    4, List.of(
                            "Historia y Teoría de la Arquitectura II",
                            "Metodología de la Investigación",
                            "B1 Communicative English",
                            "Diseño Arquitectónico IV",
                            "Electiva I",
                            "Materiales de Construcción",
                            "Geometría Descriptiva II"
                    ),

                    5, List.of(
                            "Estructura I",
                            "B1+ Communicative English",
                            "Historia y Teoría de la Arquitectura III",
                            "Sistemas Constructivos I",
                            "Diseño Arquitectónico V",
                            "Instalaciones en Edificaciones",
                            "Urbanismo y Ambiente I"
                    ),

                    6, List.of(
                            "B2 Communicative English",
                            "Estructura II",
                            "Sistemas Constructivos II",
                            "Teoría y Crítica de la Arquitectura",
                            "Urbanismo y Ambiente II",
                            "Geodesia",
                            "Diseño Arquitectónico VI"
                    ),

                    7, List.of(
                            "Estructura III",
                            "Emprendedores",
                            "Arquitectura Bioclimática",
                            "Urbanismo y Ambiente III",
                            "Lógica Paramétrica",
                            "Costo, Presupuesto y Licitación de Obras",
                            "Diseño Arquitectónico VII"
                    ),

                    8, List.of(
                            "Urbanismo y Ambiente IV",
                            "Diseño Arquitectónico VIII",
                            "Factibilidad y Valoración Ambiental",
                            "Gerencia de Proyecto",
                            "Electiva II",
                            "Prácticas Profesionales I"
                    ),

                    9, List.of(
                            "Electiva III",
                            "Prácticas Profesionales II",
                            "Diseño Arquitectónico IX",
                            "Responsabilidad Social",
                            "Ingeniería Sismorresistente",
                            "Principios de Conservación del Patrimonio"
                    ),

                    10, List.of(
                            "Electiva Culminación de Estudios"
                    )
            );

    // Catálogo de pensum disponibles

    private static final Map<String, Map<Integer, List<String>>> PENSUM =
            Map.of(
                    "Ingeniería en Sistemas", SISTEMAS,
                    "Ingeniería Civil", CIVIL,
                    "Ingeniería Industrial", INDUSTRIAL,
                    "Arquitectura", ARQUITECTURA
            );

    private PlanEstudios() {
    }

    // Obtener todas las carreras disponibles

    public static List<String> obtenerCarreras() {
        return CARRERAS;
    }

    // Obtener carreras con pensum incorporado

    public static List<String> obtenerCarrerasConPensum() {
        return CARRERAS.stream()
                .filter(PlanEstudios::tienePensum)
                .toList();
    }

    // Buscar el nombre registrado de una carrera

    public static String normalizarCarrera(String carrera) {

        if (carrera == null || carrera.isBlank()) {
            return "";
        }

        String nombre = carrera.trim();

        return CARRERAS.stream()
                .filter(c -> c.equalsIgnoreCase(nombre))
                .findFirst()
                .orElse(nombre);
    }

    // Verificar si una carrera tiene pensum

    public static boolean tienePensum(String carrera) {

        return PENSUM.containsKey(
                normalizarCarrera(carrera)
        );
    }

    // Obtener asignaturas según carrera y semestre

    public static List<String> obtenerAsignaturas(
            String carrera,
            int semestre
    ) {

        if (semestre < 1 || semestre > 10) {
            return List.of();
        }

        Map<Integer, List<String>> plan =
                PENSUM.get(normalizarCarrera(carrera));

        if (plan == null) {
            return List.of();
        }

        return plan.getOrDefault(
                semestre,
                List.of()
        );
    }

    // Mantener compatibilidad con el código anterior

    public static List<String> obtenerAsignaturas(
            int semestre
    ) {

        return obtenerAsignaturas(
                "Ingeniería en Sistemas",
                semestre
        );
    }

    // Obtener el pensum completo de una carrera

    public static Map<Integer, List<String>> obtenerPensum(
            String carrera
    ) {

        return PENSUM.getOrDefault(
                normalizarCarrera(carrera),
                Map.of()
        );
    }

    // Obtener los semestres disponibles

    public static List<Integer> obtenerSemestres(
            String carrera
    ) {

        return obtenerPensum(carrera)
                .keySet()
                .stream()
                .sorted()
                .toList();
    }

    // Contar las asignaturas de una carrera

    public static int contarAsignaturas(String carrera) {

        return obtenerPensum(carrera)
                .values()
                .stream()
                .mapToInt(List::size)
                .sum();
    }
}