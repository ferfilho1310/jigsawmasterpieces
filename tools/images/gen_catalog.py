# Gera app/src/main/assets/puzzles/catalog.json (fonte única para o app e para o script de download).
import json, pathlib

collections = [
    ("masterpieces", "Obras-primas", "Masterpieces"),
    ("impressionism", "Impressionismo", "Impressionism"),
    ("japan", "Arte japonesa", "Japanese Art"),
    ("landscapes", "Paisagens", "Landscapes"),
    ("brazil", "Arte brasileira", "Brazilian Art"),
    ("space", "Espaço", "Space"),
]

A = []
def art(id, col, artist, year, tpt, ten, fpt, fen, commons, premium=False, search=None, trim=None):
    d = dict(id=id, collection=col, file=f"puzzles/{id}.jpg", artist=artist, year=year,
             title=dict(pt=tpt, en=ten), fact=dict(pt=fpt, en=fen), premium=premium,
             commons=commons, search=search or f"{ten} {artist}")
    if trim:
        d["trim"] = trim  # [esq, topo, dir, baixo] em frações da imagem, para tirar molduras escaneadas
    A.append(d)

art("mona_lisa", "masterpieces", "Leonardo da Vinci", "c. 1503–1519", "Mona Lisa", "Mona Lisa",
    "Foi roubada do Louvre em 1911 e só reapareceu dois anos depois, em Florença. Hoje fica atrás de um vidro à prova de balas.",
    "It was stolen from the Louvre in 1911 and only turned up two years later in Florence. Today it hangs behind bulletproof glass.",
    ["Mona_Lisa,_by_Leonardo_da_Vinci,_from_C2RMF_retouched.jpg"])
art("starry_night", "masterpieces", "Vincent van Gogh", "1889", "A Noite Estrelada", "The Starry Night",
    "Van Gogh pintou a vista da janela do quarto no asilo de Saint-Rémy-de-Provence. O quadro está no MoMA, em Nova York.",
    "Van Gogh painted the view from his room at the Saint-Rémy-de-Provence asylum. The painting is at MoMA in New York.",
    ["VanGogh-starry_night_ballance1.jpg", "VanGogh-starry_night.jpg", "Van_Gogh_-_Starry_Night_-_Google_Art_Project.jpg"], trim=[0.012, 0.012, 0.022, 0.025])
art("girl_pearl", "masterpieces", "Johannes Vermeer", "c. 1665", "Moça com Brinco de Pérola", "Girl with a Pearl Earring",
    "Não é o retrato de uma pessoa real: é uma 'tronie', estudo de rosto com roupa exótica. Fica no Mauritshuis, em Haia.",
    "It is not a portrait of a real person but a 'tronie', a study of a face in exotic dress. It hangs in the Mauritshuis in The Hague.",
    ["1665_Girl_with_a_Pearl_Earring.jpg", "Meisje_met_de_parel.jpg"])
art("birth_venus", "masterpieces", "Sandro Botticelli", "c. 1484–1486", "O Nascimento de Vênus", "The Birth of Venus",
    "A deusa chega à praia sobre uma concha, soprada pelo vento Zéfiro. O quadro está na Galeria Uffizi, em Florença.",
    "The goddess reaches the shore on a scallop shell, blown by the west wind Zephyr. It hangs in the Uffizi Gallery in Florence.",
    ["Sandro_Botticelli_-_La_nascita_di_Venere_-_Google_Art_Project_-_edited.jpg", "Sandro_Botticelli_-_La_nascita_di_Venere_-_Google_Art_Project.jpg"])
art("night_watch", "masterpieces", "Rembrandt", "1642", "A Ronda Noturna", "The Night Watch",
    "Apesar do nome, a cena se passa de dia: o verniz escureceu com os séculos. A tela tem mais de 3,6 m de altura.",
    "Despite the name, the scene takes place in daytime: the varnish darkened over the centuries. The canvas is over 3.6 m tall.",
    ["The_Night_Watch_-_HD.jpg", "La_ronda_de_noche,_por_Rembrandt_van_Rijn.jpg"], trim=[0.032, 0.038, 0.032, 0.038])
art("the_kiss", "masterpieces", "Gustav Klimt", "1907–1908", "O Beijo", "The Kiss",
    "Klimt usou folhas de ouro de verdade na pintura. O governo austríaco comprou o quadro em 1908 e ele está no Belvedere, em Viena.",
    "Klimt used real gold leaf in the painting. The Austrian state bought it in 1908, and it hangs in the Belvedere in Vienna.",
    ["The_Kiss_-_Gustav_Klimt_-_Google_Cultural_Institute.jpg", "Gustav_Klimt_016.jpg"])
art("the_scream", "masterpieces", "Edvard Munch", "1893", "O Grito", "The Scream",
    "Munch criou várias versões: duas pinturas, dois pastéis e litografias. Esta, de 1893, está no Museu Nacional de Oslo.",
    "Munch made several versions: two paintings, two pastels and lithographs. This 1893 one is in the National Museum in Oslo.",
    ["Edvard_Munch,_1893,_The_Scream,_oil,_tempera_and_pastel_on_cardboard,_91_x_73_cm,_National_Gallery_of_Norway.jpg", "The_Scream.jpg"])
art("arnolfini", "masterpieces", "Jan van Eyck", "1434", "O Casal Arnolfini", "The Arnolfini Portrait",
    "O espelho redondo ao fundo reflete duas pessoas na porta. Acima dele, o pintor escreveu em latim: 'Jan van Eyck esteve aqui'.",
    "The round mirror at the back reflects two people at the door. Above it the painter wrote in Latin: 'Jan van Eyck was here'.",
    ["Van_Eyck_-_Arnolfini_Portrait.jpg"], premium=True)

art("impression_sunrise", "impressionism", "Claude Monet", "1872", "Impressão, Nascer do Sol", "Impression, Sunrise",
    "Um crítico zombou do título em 1874, chamando os pintores de 'impressionistas'. O nome pegou e virou o de um movimento inteiro.",
    "A critic mocked the title in 1874, calling the painters 'impressionists'. The name stuck and became a whole movement.",
    ["Claude_Monet,_Impression,_soleil_levant.jpg", "Monet_-_Impression,_Sunrise.jpg"])
art("water_lilies", "impressionism", "Claude Monet", "1906", "Ninfeias", "Water Lilies",
    "Monet pintou cerca de 250 quadros das ninfeias do lago do seu jardim em Giverny, nos últimos 30 anos de vida.",
    "Monet painted about 250 pictures of the water lilies in his garden pond at Giverny during the last 30 years of his life.",
    ["Claude_Monet_-_Water_Lilies_-_1906,_Ryerson.jpg"])
art("woman_parasol", "impressionism", "Claude Monet", "1875", "Mulher com Sombrinha", "Woman with a Parasol",
    "Os modelos são Camille, esposa de Monet, e Jean, o filho do casal. O quadro está na National Gallery of Art, em Washington.",
    "The models are Monet's wife Camille and their son Jean. The painting is in the National Gallery of Art in Washington.",
    ["Claude_Monet_-_Woman_with_a_Parasol_-_Madame_Monet_and_Her_Son_-_Google_Art_Project.jpg"])
art("moulin_galette", "impressionism", "Pierre-Auguste Renoir", "1876", "Baile no Moulin de la Galette", "Dance at Le Moulin de la Galette",
    "Mostra um domingo de dança em Montmartre, Paris. Uma versão menor do quadro foi vendida em 1990 por 78 milhões de dólares.",
    "It shows a Sunday dance in Montmartre, Paris. A smaller version was sold in 1990 for 78 million dollars.",
    ["Pierre-Auguste_Renoir,_Le_Moulin_de_la_Galette.jpg", "Auguste_Renoir_-_Dance_at_Le_Moulin_de_la_Galette_-_Musée_d'Orsay_RF_2739_(derivative_work_-_AutoContrast_edit_in_LCH_space).jpg"])
art("grande_jatte", "impressionism", "Georges Seurat", "1884–1886", "Tarde de Domingo na Ilha de Grande Jatte", "A Sunday on La Grande Jatte",
    "Seurat levou cerca de dois anos pintando com milhares de pontinhos de cor, a técnica chamada pontilhismo.",
    "Seurat spent about two years painting it with thousands of tiny dots of colour, the technique called pointillism.",
    ["A_Sunday_on_La_Grande_Jatte,_Georges_Seurat,_1884.jpg", "Georges_Seurat_-_A_Sunday_on_La_Grande_Jatte_--_1884_-_Google_Art_Project.jpg"])
art("sunflowers", "impressionism", "Vincent van Gogh", "1888", "Girassóis", "Sunflowers",
    "Van Gogh pintou os girassóis para decorar o quarto onde o amigo Paul Gauguin ficaria em Arles.",
    "Van Gogh painted the sunflowers to decorate the room where his friend Paul Gauguin would stay in Arles.",
    ["Vincent_Willem_van_Gogh_127.jpg"])
art("almond_blossom", "impressionism", "Vincent van Gogh", "1890", "Amendoeira em Flor", "Almond Blossom",
    "Foi um presente pelo nascimento do sobrinho, que recebeu o nome do tio: Vincent Willem.",
    "It was a gift for the birth of his nephew, who was named after him: Vincent Willem.",
    ["Vincent_van_Gogh_-_Almond_blossom_-_Google_Art_Project.jpg"])
art("cafe_terrace", "impressionism", "Vincent van Gogh", "1888", "Terraço do Café à Noite", "Café Terrace at Night",
    "Foi o primeiro quadro em que Van Gogh pintou um céu estrelado, um ano antes de A Noite Estrelada.",
    "It was the first painting in which Van Gogh painted a starry sky, a year before The Starry Night.",
    ["Van_Gogh_-_Terrasse_des_Cafés_an_der_Place_du_Forum_in_Arles_am_Abend1.jpeg"], premium=True)

art("great_wave", "japan", "Katsushika Hokusai", "c. 1831", "A Grande Onda de Kanagawa", "The Great Wave off Kanagawa",
    "É uma xilogravura, e milhares de cópias foram impressas. Repare no Monte Fuji, pequenino ao fundo, entre as ondas.",
    "It is a woodblock print, and thousands of copies were made. Look for Mount Fuji, tiny in the background between the waves.",
    ["The_Great_Wave_off_Kanagawa.jpg", "Tsunami_by_hokusai_19th_century.jpg"])
art("red_fuji", "japan", "Katsushika Hokusai", "c. 1831", "Fuji Vermelho", "Red Fuji",
    "Faz parte da mesma série da Grande Onda, as Trinta e Seis Vistas do Monte Fuji. O nome original é 'Vento Sul, Manhã Clara'.",
    "It belongs to the same series as the Great Wave, Thirty-six Views of Mount Fuji. Its original title is 'Fine Wind, Clear Morning'.",
    ["Red_Fuji_southern_wind_clear_morning.jpg"])
art("plum_garden", "japan", "Utagawa Hiroshige", "1857", "Jardim de Ameixeiras em Kameido", "Plum Park in Kameido",
    "Van Gogh admirava tanto esta gravura que fez uma cópia dela a óleo em 1887.",
    "Van Gogh admired this print so much that he made an oil copy of it in 1887.",
    ["De_pruimenboomgaard_te_Kameido-Rijksmuseum_RP-P-1956-743.jpeg", "Hiroshige_Plum_Park_in_Kameido.jpg"], search="Hiroshige Kameido plum")

art("hunters_snow", "landscapes", "Pieter Bruegel, o Velho", "1565", "Caçadores na Neve", "Hunters in the Snow",
    "Fazia parte de uma série de seis quadros sobre as épocas do ano; só cinco sobreviveram. Está no Kunsthistorisches Museum, em Viena.",
    "It was one of a series of six paintings about the seasons; only five survive. It hangs in the Kunsthistorisches Museum in Vienna.",
    ["Pieter_Bruegel_the_Elder_-_Hunters_in_the_Snow_(Winter)_-_Google_Art_Project.jpg"])
art("wanderer", "landscapes", "Caspar David Friedrich", "c. 1818", "Caminhante sobre o Mar de Névoa", "Wanderer above the Sea of Fog",
    "Virou símbolo do Romantismo alemão. O quadro está na Kunsthalle de Hamburgo.",
    "It became a symbol of German Romanticism. The painting is in the Hamburger Kunsthalle.",
    ["Caspar_David_Friedrich_-_Wanderer_above_the_sea_of_fog.jpg", "Caspar_David_Friedrich_-_Wanderer_above_the_sea_of_fog.jpeg"])
art("temeraire", "landscapes", "J. M. W. Turner", "1839", "O Temerário", "The Fighting Temeraire",
    "Em 2005, foi eleito o maior quadro da Grã-Bretanha numa votação da rádio BBC. Hoje aparece na nota de 20 libras.",
    "In 2005 it was voted Britain's greatest painting in a BBC radio poll. It now appears on the £20 note.",
    ["The_Fighting_Temeraire,_JMW_Turner,_National_Gallery.jpg", "Turner,_J._M._W._-_The_Fighting_Téméraire_tugged_to_her_Last_Berth_to_be_broken.jpg"], premium=True)

art("independence", "brazil", "Pedro Américo", "1888", "Independência ou Morte", "Independence or Death",
    "Retrata D. Pedro I às margens do Ipiranga em 7 de setembro de 1822. Foi pintado em Florença e está no Museu do Ipiranga, em São Paulo.",
    "It shows Prince Pedro by the Ipiranga stream on 7 September 1822. It was painted in Florence and hangs in the Ipiranga Museum in São Paulo.",
    ["Independence_of_Brazil_1888.jpg", "Pedro_Américo_-_Independência_ou_Morte_-_1888.jpg"])
art("caipira", "brazil", "Almeida Júnior", "1893", "Caipira Picando Fumo", "Caipira Cutting Tobacco",
    "Almeida Júnior ficou conhecido por pintar a vida do interior paulista. O quadro está na Pinacoteca de São Paulo.",
    "Almeida Júnior became known for painting country life in São Paulo state. The painting is in the Pinacoteca de São Paulo.",
    ["Almeida_Júnior_-_Caipira_Picando_Fumo,_1893.jpg", "Almeida_Júnior_-_Caipira_picando_fumo,_1893.jpg"], search="Almeida Júnior Caipira picando fumo")

art("earthrise", "space", "NASA / William Anders", "1968", "Nascer da Terra", "Earthrise",
    "Foto tirada pelo astronauta Bill Anders na véspera de Natal de 1968, durante a missão Apollo 8, a primeira a orbitar a Lua.",
    "Taken by astronaut Bill Anders on Christmas Eve 1968 during Apollo 8, the first mission to orbit the Moon.",
    ["NASA-Apollo8-Dec24-Earthrise.jpg"])
art("blue_marble", "space", "NASA / Apollo 17", "1972", "A Bolinha Azul", "The Blue Marble",
    "A tripulação da Apollo 17 fotografou a Terra inteira iluminada a cerca de 29 mil km de distância, em 7 de dezembro de 1972.",
    "The Apollo 17 crew photographed the fully lit Earth from about 29,000 km away on 7 December 1972.",
    ["The_Earth_seen_from_Apollo_17.jpg"])
art("saturn", "space", "NASA / JPL / Cassini", "2009", "Saturno no Equinócio", "Saturn at Equinox",
    "A sonda Cassini orbitou Saturno por 13 anos, de 2004 a 2017, e montou esta imagem com dezenas de fotos.",
    "The Cassini probe orbited Saturn for 13 years, from 2004 to 2017, and built this image from dozens of photos.",
    ["Saturn_during_Equinox.jpg"], premium=True)

# ---------------------------------------------------------------------------
# Obras novas da spec 002 (catálogo de 80)
# ---------------------------------------------------------------------------

# Obras-primas
art("last_supper", "masterpieces", "Leonardo da Vinci", "c. 1495–1498", "A Última Ceia", "The Last Supper",
    "Foi pintada direto na parede do refeitório de um convento em Milão, com uma técnica experimental que começou a descascar poucas décadas depois.",
    "It was painted straight onto the refectory wall of a convent in Milan, using an experimental technique that began flaking within a few decades.",
    ["Última_Cena_-_Da_Vinci_5.jpg", "The_Last_Supper_-_Leonardo_Da_Vinci_-_High_Resolution_32x16.jpg"], search="Leonardo da Vinci Last Supper Milan")
art("milkmaid", "masterpieces", "Johannes Vermeer", "c. 1658", "A Leiteira", "The Milkmaid",
    "Para o azul do avental, Vermeer usou ultramar, um pigmento feito de lápis-lazúli que custava mais que ouro. O quadro está no Rijksmuseum.",
    "For the blue apron Vermeer used ultramarine, a pigment made from lapis lazuli that cost more than gold. The painting is in the Rijksmuseum.",
    ["Johannes_Vermeer_-_Het_melkmeisje_-_Google_Art_Project.jpg"], search="Vermeer Milkmaid Rijksmuseum")
art("las_meninas", "masterpieces", "Diego Velázquez", "1656", "As Meninas", "Las Meninas",
    "Velázquez se pintou à esquerda, diante do cavalete. O rei e a rainha da Espanha aparecem só como reflexo no espelho ao fundo.",
    "Velázquez painted himself on the left, at his easel. The King and Queen of Spain appear only as a reflection in the mirror at the back.",
    ["Las_Meninas,_by_Diego_Velázquez,_from_Prado_in_Google_Earth.jpg", "Las_Meninas_01.jpg"], search="Las Meninas Velázquez Prado")
art("school_athens", "masterpieces", "Rafael", "1509–1511", "A Escola de Atenas", "The School of Athens",
    "É um afresco no Vaticano que reúne filósofos gregos. Acredita-se que Platão, no centro, tenha o rosto de Leonardo da Vinci.",
    "It is a fresco in the Vatican bringing together Greek philosophers. Plato, at the centre, is thought to have Leonardo da Vinci's face.",
    ["\"The_School_of_Athens\"_by_Raffaello_Sanzio_da_Urbino.jpg", "Raffaello_Scuola_di_Atene_numerata.jpg"], search="School of Athens Raphael fresco")
art("creation_adam", "masterpieces", "Michelangelo", "c. 1512", "A Criação de Adão", "The Creation of Adam",
    "Faz parte do teto da Capela Sistina, que Michelangelo levou quatro anos para pintar, de 1508 a 1512, em pé sobre andaimes.",
    "It is part of the Sistine Chapel ceiling, which Michelangelo spent four years painting, from 1508 to 1512, standing on scaffolding.",
    ["Michelangelo_-_Creation_of_Adam_(cropped).jpg", "Creación_de_Adán_(Miguel_Ángel).jpg"], search="Michelangelo Creation of Adam")
art("tower_babel", "masterpieces", "Pieter Bruegel, o Velho", "1563", "A Torre de Babel", "The Tower of Babel",
    "A torre lembra o Coliseu de Roma, que Bruegel tinha visto em viagem à Itália. Há centenas de pequenos trabalhadores espalhados pela obra.",
    "The tower recalls the Colosseum in Rome, which Bruegel had seen on a trip to Italy. Hundreds of tiny workers are scattered across it.",
    ["Pieter_Bruegel_the_Elder_-_The_Tower_of_Babel_(Vienna)_-_Google_Art_Project_-_edited.jpg", "Pieter_Bruegel_the_Elder_-_The_Tower_of_Babel_(Vienna)_-_Google_Art_Project.jpg"], search="Bruegel Tower of Babel Vienna")
art("ambassadors", "masterpieces", "Hans Holbein, o Jovem", "1533", "Os Embaixadores", "The Ambassadors",
    "A mancha estranha na parte de baixo é uma caveira distorcida: ela só aparece direito quando se olha o quadro bem de lado.",
    "The strange shape at the bottom is a distorted skull: it only looks right when you view the painting from the side.",
    ["Hans_Holbein_the_Younger_-_The_Ambassadors_-_Google_Art_Project.jpg"], search="Holbein The Ambassadors National Gallery")
art("vertumnus", "masterpieces", "Giuseppe Arcimboldo", "1591", "Vertumno", "Vertumnus",
    "É um retrato do imperador Rodolfo II como o deus romano das estações, montado inteiro com frutas, legumes e flores.",
    "It is a portrait of Emperor Rudolf II as the Roman god of the seasons, made entirely of fruits, vegetables and flowers.",
    ["Vertumnus_årstidernas_gud_målad_av_Giuseppe_Arcimboldo_1591_-_Skoklosters_slott_-_91503.jpg"], search="Arcimboldo Vertumnus")
art("calling_matthew", "masterpieces", "Caravaggio", "1599–1600", "A Vocação de São Mateus", "The Calling of Saint Matthew",
    "A luz entra pela direita como um holofote e segue a mão de Cristo apontando. O quadro continua na igreja de São Luís dos Franceses, em Roma.",
    "The light comes in from the right like a spotlight, following Christ's pointing hand. The painting is still in San Luigi dei Francesi in Rome.",
    ["The_Calling_of_Saint_Matthew-Caravaggo_(1599-1600).jpg"], search="Caravaggio Calling of Saint Matthew")
art("view_delft", "masterpieces", "Johannes Vermeer", "c. 1660–1661", "Vista de Delft", "View of Delft",
    "O escritor Marcel Proust dizia que esta era a pintura mais bonita do mundo. Ela está no Mauritshuis, em Haia.",
    "The writer Marcel Proust called it the most beautiful painting in the world. It hangs in the Mauritshuis in The Hague.",
    ["Vermeer-view-of-delft.jpg"], search="Vermeer View of Delft Mauritshuis")

# Impressionismo e pós-impressionismo
art("japanese_bridge", "impressionism", "Claude Monet", "1899", "A Ponte Japonesa", "The Japanese Footbridge",
    "Monet mandou construir a ponte e o lago de ninfeias no próprio jardim, em Giverny, e os pintou dezenas de vezes.",
    "Monet had the bridge and the water-lily pond built in his own garden at Giverny, and painted them dozens of times.",
    ["Claude_Monet_-_The_Water_Lily_Pond_-_Google_Art_Project.jpg"], search="Monet Bridge over a Pond of Water Lilies 1899")
art("poppies", "impressionism", "Claude Monet", "1873", "Papoulas", "Poppies",
    "A mesma dupla de mãe e filho aparece duas vezes no campo: no alto da colina e em primeiro plano. O quadro está no Museu d'Orsay.",
    "The same mother and child appear twice in the field: at the top of the hill and in the foreground. The painting is in the Musée d'Orsay.",
    ["Claude_Monet_-_Poppy_Field_-_Google_Art_Project.jpg", "Claude_Monet_037.jpg"], search="Monet Coquelicots 1873 Orsay")
art("rouen_cathedral", "impressionism", "Claude Monet", "1894", "Catedral de Rouen", "Rouen Cathedral",
    "Monet pintou a fachada da catedral mais de 30 vezes, em horas e luzes diferentes, alugando salas em frente para trabalhar.",
    "Monet painted the cathedral's façade more than 30 times, in different hours and light, renting rooms across the street to work.",
    ["Claude_Monet_-_Rouen_Cathedral,_Facade_(Sunset).JPG", "Claude_Monet_-_Rouen_Cathedral,_West_Facade,_Sunlight_-_Google_Art_Project.jpg"], search="Monet Rouen Cathedral facade sunlight")
art("dance_class", "impressionism", "Edgar Degas", "1874", "A Aula de Dança", "The Dance Class",
    "Degas fez centenas de obras com bailarinas, quase sempre nos ensaios e bastidores, e não no palco.",
    "Degas made hundreds of works showing dancers, almost always at rehearsals and backstage rather than on stage.",
    ["Edgar_Degas_-_The_Ballet_Class_-_Google_Art_Project.jpg"], search="Degas The Dance Class 1874")
art("boating_party", "impressionism", "Pierre-Auguste Renoir", "1880–1881", "O Almoço dos Barqueiros", "Luncheon of the Boating Party",
    "A moça brincando com o cachorrinho, à esquerda, é Aline Charigot, que mais tarde se casou com Renoir.",
    "The young woman playing with the little dog, on the left, is Aline Charigot, who later married Renoir.",
    ["Pierre-Auguste_Renoir_-_Luncheon_of_the_Boating_Party_-_Google_Art_Project.jpg"], search="Renoir Luncheon of the Boating Party")
art("folies_bergere", "impressionism", "Édouard Manet", "1882", "Um Bar no Folies-Bergère", "A Bar at the Folies-Bergère",
    "Foi a última grande obra de Manet. O reflexo no espelho atrás da moça não bate com a cena, e até hoje se discute de propósito.",
    "It was Manet's last major work. The reflection in the mirror behind the barmaid doesn't match the scene, which is still debated today.",
    ["Edouard_Manet,_A_Bar_at_the_Folies-Bergère.jpg"], search="Manet Bar at the Folies-Bergere")
art("paris_rainy", "impressionism", "Gustave Caillebotte", "1877", "Rua de Paris, Dia Chuvoso", "Paris Street; Rainy Day",
    "Mostra os novos bulevares largos da reforma de Paris daquela época. O quadro é enorme: quase 3 metros de largura.",
    "It shows the wide new boulevards from the rebuilding of Paris at the time. The canvas is huge: almost 3 metres wide.",
    ["Gustave_Caillebotte_-_Paris_Street;_Rainy_Day_-_Google_Art_Project.jpg"], search="Caillebotte Paris Street Rainy Day")
art("card_players", "impressionism", "Paul Cézanne", "c. 1892–1895", "Os Jogadores de Cartas", "The Card Players",
    "Cézanne pintou cinco versões desta cena com camponeses da sua região. Uma delas foi vendida por mais de 250 milhões de dólares.",
    "Cézanne painted five versions of this scene with farm workers from his region. One of them sold for more than 250 million dollars.",
    ["Les_Joueurs_de_cartes,_par_Paul_Cézanne.jpg", "Paul_Cézanne,_Les_joueurs_de_carte_(1892-95).jpg"], search="Cézanne Card Players Orsay")
art("sainte_victoire", "impressionism", "Paul Cézanne", "c. 1887", "Monte Sainte-Victoire", "Mont Sainte-Victoire",
    "Cézanne pintou esta montanha perto de casa, no sul da França, dezenas de vezes ao longo da vida.",
    "Cézanne painted this mountain near his home in southern France dozens of times over his life.",
    ["Paul_Cézanne_-_Mont_Sainte-Victoire_-_Google_Art_Project.jpg"], search="Cézanne Mont Sainte-Victoire")
art("bedroom_arles", "impressionism", "Vincent van Gogh", "1888", "O Quarto em Arles", "The Bedroom",
    "Van Gogh gostou tanto do quadro do próprio quarto que pintou três versões. Repare que a perspectiva é de propósito meio torta.",
    "Van Gogh liked the painting of his own bedroom so much that he made three versions. Notice the deliberately skewed perspective.",
    ["Vincent_van_Gogh_-_De_slaapkamer_-_Google_Art_Project.jpg"], search="Van Gogh Bedroom in Arles")
art("wheatfield_cypresses", "impressionism", "Vincent van Gogh", "1889", "Campo de Trigo com Ciprestes", "Wheat Field with Cypresses",
    "Em carta ao irmão, Van Gogh disse que os ciprestes eram tão bonitos quanto um obelisco egípcio.",
    "In a letter to his brother, Van Gogh said cypresses were as beautiful as an Egyptian obelisk.",
    ["Vincent_van_Gogh_-_Wheat_Field_with_Cypresses_(1889).jpg", "Wheat-Field-with-Cypresses-(1889)-Vincent-van-Gogh-Met.jpg"], search="Van Gogh Wheat Field with Cypresses")
art("irises", "impressionism", "Vincent van Gogh", "1889", "Íris", "Irises",
    "Van Gogh pintou as íris na primeira semana no asilo de Saint-Rémy. Em 1987, o quadro foi vendido por cerca de 54 milhões de dólares.",
    "Van Gogh painted the irises in his first week at the Saint-Rémy asylum. In 1987 it sold for about 54 million dollars.",
    ["Irises-Vincent_van_Gogh.jpg"], search="Van Gogh Irises Getty")
art("rhone_night", "impressionism", "Vincent van Gogh", "1888", "Noite Estrelada sobre o Ródano", "Starry Night Over the Rhône",
    "Pintada em Arles, à beira do rio Ródano: as luzes a gás da cidade se refletem na água sob a Ursa Maior.",
    "Painted in Arles on the banks of the Rhône: the town's gas lights reflect in the water beneath the Big Dipper.",
    ["Starry_Night_Over_the_Rhone.jpg"], search="Starry Night Over the Rhone Van Gogh")
art("adele", "impressionism", "Gustav Klimt", "1907", "Retrato de Adele Bloch-Bauer I", "Portrait of Adele Bloch-Bauer I",
    "Confiscado pelos nazistas, o quadro só voltou à família em 2006, depois de uma longa batalha na Justiça que virou o filme 'A Dama Dourada'.",
    "Seized by the Nazis, the painting was only returned to the family in 2006 after a long legal battle that became the film 'Woman in Gold'.",
    ["Gustav_Klimt_046.jpg", "Gustav_Klimt,_1907,_Adele_Bloch-Bauer_I,_Neue_Galerie_New_York.jpg"], search="Klimt Adele Bloch-Bauer I")

# Arte japonesa
art("thunder_storm", "japan", "Katsushika Hokusai", "c. 1831", "Tempestade sob o Cume", "Rainstorm Beneath the Summit",
    "Enquanto o pico do Fuji fica no céu limpo, um raio vermelho corta a tempestade na base da montanha.",
    "While Fuji's peak stands in clear sky, a red bolt of lightning cuts through the storm at the foot of the mountain.",
    ["Lightnings_below_the_summit.jpg"], search="Hokusai Rainstorm Beneath the Summit")
art("kirifuri", "japan", "Katsushika Hokusai", "c. 1832", "Cachoeira Kirifuri", "Kirifuri Waterfall",
    "Faz parte da série 'Viagem pelas Cachoeiras das Províncias'. Os viajantes no canto mostram o tamanho da queda-d'água.",
    "It belongs to the series 'A Tour of the Waterfalls of the Provinces'. The travellers in the corner show the size of the falls.",
    ["Kirifuri_Waterfall_at_Kurokami_Mountain_in_Shimotsuke.jpg"], search="Hokusai Kirifuri Waterfall Kurokami")
art("sudden_shower", "japan", "Utagawa Hiroshige", "1857", "Chuva Repentina na Ponte Ōhashi", "Sudden Shower over Ōhashi Bridge",
    "A chuva é feita de finíssimas linhas gravadas em dois tons. Van Gogh também copiou esta gravura em 1887.",
    "The rain is made of very fine lines cut in two tones. Van Gogh also copied this print in 1887.",
    ["Hiroshige_Atake_sous_une_averse_soudaine.jpg", "Sudden_Shower_over_Shin-Ōhashi_bridge_and_Atake_(Ōhashi_Atake_no_yūdachi),_from_the_series_One_Hundred_Famous_Views_of_Edo_(Meisho_Edo_hyakkei)_MET_DP122150.jpg"], search="Hiroshige Sudden Shower Ohashi Bridge Atake")
art("fireworks_ryogoku", "japan", "Utagawa Hiroshige", "1858", "Fogos de Artifício em Ryōgoku", "Fireworks at Ryōgoku",
    "Mostra a festa de fogos sobre o rio Sumida, em Edo, a atual Tóquio. A tradição de verão continua até hoje.",
    "It shows the fireworks festival over the Sumida River in Edo, today's Tokyo. The summer tradition continues today.",
    ["Hiroshige,_Fireworks_at_Ryogoku.jpg"], premium=True, search="Hiroshige Fireworks Ryogoku")
art("three_beauties", "japan", "Kitagawa Utamaro", "c. 1793", "Três Belezas do Presente", "Three Beauties of the Present Day",
    "Utamaro ficou famoso pelos retratos de mulheres da Edo de seu tempo. Cada rosto é diferente, algo novo nas gravuras da época.",
    "Utamaro became famous for portraits of the women of Edo in his day. Each face is different, something new in prints of the time.",
    ["Three_Beauties_of_the_Present_Day_by_Utamaro.jpg"], search="Utamaro Three Beauties of the Present Day")

# Paisagens
art("rain_steam", "landscapes", "J. M. W. Turner", "1844", "Chuva, Vapor e Velocidade", "Rain, Steam and Speed",
    "Mostra um trem atravessando uma ponte sobre o Tâmisa. Procure: há uma lebre correndo à frente da locomotiva.",
    "It shows a train crossing a bridge over the Thames. Look closely: there is a hare running ahead of the locomotive.",
    ["Turner_-_Rain,_Steam_and_Speed_-_National_Gallery_file.jpg"], search="Turner Rain Steam and Speed")
art("hay_wain", "landscapes", "John Constable", "1821", "A Carroça de Feno", "The Hay Wain",
    "Foi pintada perto do moinho de Flatford, na Inglaterra. A casinha à esquerda existe até hoje.",
    "It was painted near Flatford Mill in England. The cottage on the left still stands today.",
    ["John_Constable_The_Hay_Wain.jpg", "Constable_-_The_Hay_Wain.jpg"], search="Constable The Hay Wain")
art("sea_of_ice", "landscapes", "Caspar David Friedrich", "c. 1823–1824", "O Mar de Gelo", "The Sea of Ice",
    "Entre as placas de gelo há os restos de um navio esmagado, difícil de achar à primeira vista.",
    "Among the slabs of ice lie the remains of a crushed ship, hard to spot at first glance.",
    ["Caspar_David_Friedrich_-_Das_Eismeer_-_Hamburger_Kunsthalle_-_02.jpg"], search="Caspar David Friedrich Sea of Ice")
art("ninth_wave", "landscapes", "Ivan Aivazovsky", "1850", "A Nona Onda", "The Ninth Wave",
    "Os marinheiros acreditavam que a nona onda de uma tempestade era a mais forte. O quadro está no Museu Russo, em São Petersburgo.",
    "Sailors believed the ninth wave of a storm was the strongest. The painting is in the Russian Museum in Saint Petersburg.",
    ["Hovhannes_Aivazovsky_-_The_Ninth_Wave_-_Google_Art_Project.jpg"], search="Aivazovsky Ninth Wave")
art("morning_pines", "landscapes", "Ivan Shishkin", "1889", "Manhã numa Floresta de Pinheiros", "Morning in a Pine Forest",
    "Os ursos foram pintados por outro artista, Konstantin Savitsky. O quadro ficou famoso na Rússia por estampar papéis de bala.",
    "The bears were painted by another artist, Konstantin Savitsky. The picture became famous in Russia by appearing on candy wrappers.",
    ["Shishkin,_Ivan_-_Morning_in_a_Pine_Forest.jpg"], search="Shishkin Morning in a Pine Forest")
art("oxbow", "landscapes", "Thomas Cole", "1836", "O Oxbow", "The Oxbow",
    "Mostra uma curva do rio Connecticut depois de uma tempestade. Cole escondeu letras hebraicas nas clareiras da encosta ao fundo.",
    "It shows a bend of the Connecticut River after a storm. Cole hid Hebrew letters in the clearings on the far hillside.",
    ["Cole_Thomas_The_Oxbow_(The_Connecticut_River_near_Northampton_1836).jpg"], search="Thomas Cole The Oxbow")
art("sierra_nevada", "landscapes", "Albert Bierstadt", "1868", "Entre a Sierra Nevada", "Among the Sierra Nevada",
    "Não é um lugar exato: Bierstadt juntou montanhas, lago e cachoeiras de vários esboços para criar a paisagem ideal do Oeste americano.",
    "It is not an exact place: Bierstadt combined mountains, lake and waterfalls from several sketches into an ideal American West.",
    ["Albert_Bierstadt_-_Among_the_Sierra_Nevada,_California_-_Google_Art_Project.jpg"], search="Bierstadt Among the Sierra Nevada California")

# Arte brasileira
art("first_mass", "brazil", "Victor Meirelles", "1860", "Primeira Missa no Brasil", "The First Mass in Brazil",
    "Foi a primeira pintura de um artista brasileiro aceita no Salão de Paris, em 1861. Está no Museu Nacional de Belas Artes, no Rio.",
    "It was the first painting by a Brazilian artist accepted at the Paris Salon, in 1861. It is in the National Museum of Fine Arts in Rio.",
    ["Meirelles-primeiramissa2.jpg", "Victor_Meirelles_-_'Primeira_Missa_no_Brasil',_1860,_óleo_sobre_tela,_268_x_356_cm,_Museu_Nacional_de_Belas_Artes,_Rio_de_Janeiro.jpg"], search="Victor Meirelles Primeira Missa no Brasil")
art("saudade", "brazil", "Almeida Júnior", "1899", "Saudade", "Longing",
    "Uma das últimas obras de Almeida Júnior, que morreu no mesmo ano. A moça chora diante de uma fotografia.",
    "One of Almeida Júnior's last works; he died the same year. The young woman weeps before a photograph.",
    ["Almeida_Júnior_-_Saudade.jpg", "Almeida_Júnior_-_Saudade,_1899.jpg"], search="Almeida Júnior Saudade 1899")
art("violeiro", "brazil", "Almeida Júnior", "1899", "O Violeiro", "The Viola Player",
    "Mostra um caipira tocando viola na janela de casa. A viola caipira é símbolo da música do interior paulista.",
    "It shows a countryman playing the viola at his window. The viola caipira is a symbol of the music of rural São Paulo.",
    ["Almeida_Júnior_-_O_Violeiro,_1899.jpg"], premium=True, search="Almeida Júnior O Violeiro")
art("leitura", "brazil", "Almeida Júnior", "1892", "Leitura", "Reading",
    "Uma moça lê numa varanda numa tarde tranquila: cenas do dia a dia como esta eram raras na pintura acadêmica da época.",
    "A young woman reads on a veranda on a quiet afternoon: everyday scenes like this were rare in academic painting at the time.",
    ["Almeida_Júnior_-_Leitura,_1892.jpg"], search="Almeida Júnior Leitura 1892")
art("moncao", "brazil", "Almeida Júnior", "1897", "Partida da Monção", "Departure of the Monsoon",
    "Mostra a saída de uma expedição de canoas pelo rio Tietê, em Porto Feliz, rumo a Mato Grosso, nos tempos coloniais.",
    "It shows a canoe expedition setting off on the Tietê River at Porto Feliz, bound for Mato Grosso, in colonial times.",
    ["Almeida_Júnior_-_Partida_da_Monção,_1897.jpg"], search="Almeida Júnior Partida da Monção")
art("visconti_trigal", "brazil", "Eliseu Visconti", "c. 1916", "Moça no Trigal", "Girl in the Wheat Field",
    "Visconti também pintou o pano de boca e o teto do Theatro Municipal do Rio de Janeiro.",
    "Visconti also painted the stage curtain and the ceiling of the Theatro Municipal in Rio de Janeiro.",
    ["Eliseu_Visconti_-_Moça_no_trigal.jpg"], search="Eliseu Visconti Moça no trigal")
art("ventania", "brazil", "Antônio Parreiras", "1888", "Ventania", "Gale",
    "Parreiras foi um dos grandes paisagistas do Brasil. Sua casa-ateliê em Niterói virou o Museu Antônio Parreiras.",
    "Parreiras was one of Brazil's great landscape painters. His home and studio in Niterói became the Antônio Parreiras Museum.",
    ["Antônio_Parreiras_-_Ventania.jpg"], search="Antônio Parreiras Ventania")
art("calixto_santos", "brazil", "Benedito Calixto", "1893", "Proclamação da República", "Proclamation of the Republic",
    "Calixto pintou a cena de 15 de novembro de 1889 apenas quatro anos depois do acontecimento, com as tropas reunidas no Rio de Janeiro.",
    "Calixto painted the events of 15 November 1889 just four years later, with the troops gathered in Rio de Janeiro.",
    ["Proclamação_da_República_by_Benedito_Calixto_1893.jpg"], search="Benedito Calixto Proclamação da República")

# Espaço (NASA, sem pessoas)
art("pluto", "space", "NASA / New Horizons", "2015", "Plutão", "Pluto",
    "A região clara em forma de coração se chama Tombaugh Regio, em homenagem a Clyde Tombaugh, que descobriu Plutão em 1930.",
    "The bright heart-shaped region is called Tombaugh Regio, after Clyde Tombaugh, who discovered Pluto in 1930.",
    ["Pluto_in_True_Color_-_High-Res.jpg"], search="Pluto true color New Horizons")
art("jupiter", "space", "NASA / JPL / Cassini", "2000", "Júpiter", "Jupiter",
    "A Grande Mancha Vermelha é uma tempestade maior que a Terra, observada há mais de 150 anos.",
    "The Great Red Spot is a storm bigger than Earth, observed for more than 150 years.",
    ["Jupiter_by_Cassini-Huygens.jpg"], search="Jupiter Cassini true color")
art("earth_night", "space", "NASA", "2012", "A Terra à Noite", "Earth at Night",
    "A imagem foi montada com fotos noturnas de um satélite, tiradas ao longo de várias noites sem nuvens.",
    "The image was assembled from night-time satellite photos taken over many cloud-free nights.",
    ["The_earth_at_night.jpg", "Earth's_City_Lights_by_DMSP,_1994-1995_(large).jpg"], search="Black Marble Earth at night NASA")
art("sun_sdo", "space", "NASA / SDO", "2010", "O Sol", "The Sun",
    "Foto do Observatório de Dinâmica Solar em luz ultravioleta, que mostra as camadas mais quentes da atmosfera do Sol.",
    "A photo from the Solar Dynamics Observatory in ultraviolet light, showing the hottest layers of the Sun's atmosphere.",
    ["The_Sun_by_the_Atmospheric_Imaging_Assembly_of_NASA's_Solar_Dynamics_Observatory_-_20100819.jpg"], search="Sun Solar Dynamics Observatory AIA")

# desafios "Encontre o detalhe"
import sys
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from details import DETAILS
for d in A:
    if d["id"] in DETAILS:
        x, y, r, qpt, qen, apt, aen = DETAILS[d["id"]]
        d["detail"] = dict(x=x, y=y, r=r, question=dict(pt=qpt, en=qen), answer=dict(pt=apt, en=aen))

out = dict(collections=[dict(id=i, name=dict(pt=p, en=e)) for i, p, e in collections], artworks=A)
path = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/puzzles/catalog.json"
path.write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
print(f"{len(A)} obras -> {path}")
