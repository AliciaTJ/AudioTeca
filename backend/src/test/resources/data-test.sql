

INSERT INTO VIDEO (
    DESCRIPCION, DURACION, TIPO, TITULO, URL, CANAL, URL_MINIATURA
) 
VALUES('I hBell', 7745, 'MUSICA', 'Hollow Knight Silkso	ng - Calm Study Background Music', 'https://www.youtube.com/watch?v=XaWjY0pGhFs&list=RDXaWjY0pGhFs&start_radio=1', 'Soft Study', 'https://i.ytimg.com/vi/XaWjY0pGhFs/hqdefault.jpg');
INSERT INTO VIDEO (
    DESCRIPCION, DURACION, TIPO, TITULO, URL, CANAL, URL_MINIATURA
)
VALUES( 'arkin:
https://hollowknight.fandom.com/', 3601, 'OTROS', 'Hollow Knight - White Lady OST (1 hour)', 'https://www.youtube.com/watch?v=5QxyMKeY7ro&list=RD5QxyMKeY7ro&start_radio=1&rv=XaWjY0pGhFs', 'Brócolis Gostosinho 🥦', 'https://i.ytimg.com/vi/5QxyMKeY7ro/hqdefault.jpg');
INSERT INTO VIDEO (
    DESCRIPCION, DURACION, TIPO, TITULO, URL, CANAL, URL_MINIATURA
)
VALUES( 'Such a good song for such a vile place', 3669, 'AUDIOLIBRO', 'Hollow Knight: Silksong - Bilewater || 1 Hour Version', 'https://www.youtube.com/watch?v=Qy6pC37Oux4&list=RDQy6pC37Oux4&start_radio=1&t=455s', 'Yuri', 'https://i.ytimg.com/vi/Qy6pC37Oux4/hqdefault.jpg');
INSERT INTO VIDEO (
    DESCRIPCION, DURACION, TIPO, TITULO, URL, CANAL, URL_MINIATURA
)
VALUES( 'Here is all the boss & Mini themes for Hollow Knight and DLC enjoy
18', 3726, 'OTROS', 'Hollow Knight - All Boss Themes + DLC', 'https://www.youtube.com/watch?v=lN8i04jbWFU&list=RDlN8i04jbWFU&start_radio=1&pp=oAcB', 'David The Music Man', 'https://i.ytimg.com/vi/lN8i04jbWFU/hqdefault.jpg');

INSERT INTO PUBLIC.USUARIO
(ID, EMAIL, NOMBRE)
VALUES(1, 'alicia@alicia.com', 'Alicia');

INSERT INTO PUBLIC.PROGRESO_VIDEO
(ID, ACTUALIZADO_EN, DURACION_SEGUNDOS, POSICION_SEGUNDOS, USUARIO_ID, VIDEO_ID)
VALUES(33, '2026-11-16 08:43:28.939', 7745, 154, 1, 1);
INSERT INTO PUBLIC.PROGRESO_VIDEO
(ID, ACTUALIZADO_EN, DURACION_SEGUNDOS, POSICION_SEGUNDOS, USUARIO_ID, VIDEO_ID)
VALUES(72, '2026-11-16 11:03:42.176', 3601, 4, 1, 2);
INSERT INTO PUBLIC.PROGRESO_VIDEO
(ID, ACTUALIZADO_EN, DURACION_SEGUNDOS, POSICION_SEGUNDOS, USUARIO_ID, VIDEO_ID)
VALUES(74, '2026-11-16 11:03:33.497', 3726, 4, 1, 3);