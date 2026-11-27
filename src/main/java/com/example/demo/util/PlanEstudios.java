package com.example.demo.util;

import java.util.List;
import java.util.Map;

public class PlanEstudios {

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

    public static List<String> obtenerAsignaturas(
            int semestre) {

        return SISTEMAS.getOrDefault(
                semestre, List.of()
        );
    }
}