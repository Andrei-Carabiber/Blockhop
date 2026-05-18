/**
 *
 * @param backendLevel A level Object is obtained by callin getLevelPlayable() from publishedLevelsApi.js
 */

const FALLBACK_MAP_WIDTH = 256;
const MAP_HEIGHT = 14;
export default function translateLevelToTiledJSON(backendLevel) {
    const tiles2D = backendLevel.worldLayer.tiles || [];

    // Keep the full backend map width so Phaser camera bounds match the editor.
    const sourceRows = tiles2D.slice(0, MAP_HEIGHT);
    const rowWidth = sourceRows.reduce(
        (max, row) => Array.isArray(row) ? Math.max(max, row.length) : max,
        0
    );
    const width = Math.max(rowWidth, FALLBACK_MAP_WIDTH);
    const trimmed = sourceRows.map(row => {
        const cells = Array.isArray(row) ? row.slice(0, width) : [];
        while (cells.length < width) cells.push(0);
        return cells;
    });
    const flatData = trimmed.flat();
    const height = trimmed.length;

    const rawObjects = backendLevel.objectLayer.objects || [];
    const TILE_SIZE = 128;
    // Maps backend ObjectType → tile GID (tile id + firstgid=1)
    // Tile IDs come from the tileset defined below in this file.
    const GID_MAP = {
        SPAWN: 51,  // Start_Flag        (id 50  = flag_green_a)
        COIN_BRONZE: 35,  // Item_Coin_Bronze   (id 34  = coin_bronze)
        COIN_SILVER: 39,  // Item_Coin_Silver   (id 38  = coin_silver)
        COIN_GOLD: 37,  // Item_Coin_Gold     (id 36  = coin_gold)
        ENEMY_SLIME: 64, // Enemy_Slime_Normal (id 63, placeholder)
        ENEMY_SNAIL: 65, // Enemy_Snail        (id 64, placeholder)
        DECORATION: 32,  // Decoration         (id 31  = bush)
        DECORATION_2: 46, // Decoration         (id 45 = grass purple)
        DECORATION_3: 33,  // Decoration         (id 32  = cactus)
        BOX: 9,   // Box                (id 8   = block_coin)
        EXIT: 42,  // Door_Closed        (id 41  = door_closed)
    };
    const CONTENT_TYPE_MAP = {
        COIN_BRONZE: 'Item_Coin_Bronze',
        COIN_SILVER: 'Item_Coin_Silver',
        COIN_GOLD: 'Item_Coin_Gold',
    };
    const objectsArray = rawObjects.map((obj, idx) => {
        const gid = GID_MAP[obj.type];
        if (gid === undefined) return null;
        const tiledObj = {
            id: idx + 1,
            name: '',
            type: '',
            gid,
            x: obj.x * TILE_SIZE,
            y: (obj.y + 1) * TILE_SIZE,
            width: TILE_SIZE,
            height: TILE_SIZE,
            rotation: 0,
            visible: true,
        };
        if (obj.content && obj.content !== 'NONE' && CONTENT_TYPE_MAP[obj.content]) {
            tiledObj.properties = [{ name: 'Content', type: 'string', value: CONTENT_TYPE_MAP[obj.content] }];
        }
        return tiledObj;
    }).filter(o => o !== null);

    const rawCheckpoints = backendLevel.checkpoints || [];
    const checkpointObjects = rawCheckpoints.map((cp, idx) => ({
        id: objectsArray.length + idx + 1,
        name: '',
        type: 'Checkpoint',
        gid: GID_MAP.SPAWN,
        x: cp.x * TILE_SIZE,
        y: (cp.y + 1) * TILE_SIZE,
        width: TILE_SIZE,
        height: TILE_SIZE,
        rotation: 0,
        visible: true,
        properties: [{ name: 'checkpointIndex', type: 'int', value: idx }],
    }));
    const allObjects = objectsArray.concat(checkpointObjects);

    return {
        "checkpoints": rawCheckpoints.map((cp) => ({ x: cp.x * TILE_SIZE + TILE_SIZE / 2, y: (cp.y + 1) * TILE_SIZE - TILE_SIZE / 2 })),
        "backgroundcolor": "#000000",
        "compressionlevel": -1,
        "height": height,
        "infinite": false,
        "layers": [
            {
                "data": flatData, //worldLayer
                "height": height,
                "id": 1,
                "name": "World",
                "opacity": 1,
                "type": "tilelayer",
                "visible": true,
                "width": width,
                "x": 0,
                "y": 0
            },
            {
                "draworder": "topdown",
                "id": 4,
                "name": "QMLayer",
                "objects": allObjects, //objectLayer + checkpoints
                "opacity": 1,
                "type": "objectgroup",
                "visible": true,
                "x": 0,
                "y": 0
            }
        ],
        "nextlayerid": 5,
        "nextobjectid": 116,
        "orientation": "orthogonal",
        "renderorder": "right-down",
        "tiledversion": "1.11.2",
        "tileheight": 128,
        "tilesets": [
            {
                "columns": 18,
                "firstgid": 1,
                "image": "tiles.png",
                "imageheight": 2321,
                "imagewidth": 2321,
                "margin": 0,
                "name": "tiles",
                "spacing": 1,
                "tilecount": 324,
                "tileheight": 128,
                "tilewidth": 128,
                "tiles": [
                    {
                        "id": 0,
                        "type": "Ground"
                    },
                    {
                        "id": 5,
                        "type": "ExclamationMark"
                    },
                    {
                        "id": 6,
                        "type": "ExclamationMark"
                    },
                    {
                        "id": 7,
                        "type": "Ground"
                    },
                    {
                        "id": 8,
                        "type": "Box"
                    },
                    {
                        "id": 9,
                        "type": "BoxDouble"
                    },
                    {
                        "id": 10,
                        "type": "Ground"
                    },
                    {
                        "id": 11,
                        "type": "Damage"
                    },
                    {
                        "id": 16,
                        "type": "Ground"
                    },
                    {
                        "id": 27,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 30,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 0,
                                    "id": 2,
                                    "name": "",
                                    "polygon": [
                                        {
                                            "x": 0,
                                            "y": 0
                                        },
                                        {
                                            "x": 17.930758455073,
                                            "y": -18.699219531719
                                        },
                                        {
                                            "x": 108.865319191515,
                                            "y": -18.1869121472884
                                        },
                                        {
                                            "x": 124.49069441665,
                                            "y": -2.56153692215329
                                        },
                                        {
                                            "x": 124.49069441665,
                                            "y": 17.6746047628577
                                        },
                                        {
                                            "x": 108.865319191515,
                                            "y": 34.3245947568541
                                        },
                                        {
                                            "x": 17.930758455073,
                                            "y": 34.0684410646388
                                        },
                                        {
                                            "x": -1.02461476886132,
                                            "y": 13.5761456874124
                                        }
                                    ],
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 0,
                                    "x": 1.7930758455073,
                                    "y": 18.699219531719
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": false
                            }
                        ],
                        "type": "Semisolid"
                    },
                    {
                        "id": 31,
                        "type": "Decoration"
                    },
                    {
                        "id": 32,
                        "type": "Decoration"
                    },
                    {
                        "id": 34,
                        "type": "Item_Coin_Bronze"
                    },
                    {
                        "id": 35,
                        "type": "Item_Coin_Bronze_Side"
                    },
                    {
                        "id": 36,
                        "type": "Item_Coin_Gold"
                    },
                    {
                        "id": 37,
                        "type": "Item_Coin_Gold_Side"
                    },
                    {
                        "id": 38,
                        "type": "Item_Coin_Silver"
                    },
                    {
                        "id": 39,
                        "type": "Item_Coin_Silver_Side"
                    },
                    {
                        "id": 41,
                        "type": "Door_Closed"
                    },
                    {
                        "id": 42,
                        "type": "Door_Closed_Top"
                    },
                    {
                        "id": 43,
                        "type": "Door_Open"
                    },
                    {
                        "id": 44,
                        "type": "Door_Open_Top"
                    },
                    {
                        "id": 45,
                        "type": "Decoration"
                    },
                    {
                        "id": 50,
                        "type": "Start_Flag"
                    },
                    {
                        "id": 51,
                        "type": "Start_Flag_B"
                    },
                    {
                        "id": 61,
                        "type": "Decoration"
                    },
                    {
                        "id": 62,
                        "type": "Decoration"
                    },
                    { "id": 63, "type": "Enemy_Slime_Normal" },
                    { "id": 64, "type": "Enemy_Snail" },
                    {
                        "id": 121,
                        "type": "Decoration"
                    },
                    {
                        "id": 122,
                        "type": "Decoration"
                    },
                    {
                        "id": 123,
                        "type": "Decoration"
                    },
                    {
                        "id": 124,
                        "type": "Decoration"
                    },
                    {
                        "id": 126,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 0,
                                    "id": 4,
                                    "name": "",
                                    "polygon": [
                                        {
                                            "x": 0,
                                            "y": 0
                                        },
                                        {
                                            "x": -8.45307184310586,
                                            "y": 4.35461276766059
                                        },
                                        {
                                            "x": -15.1130678407044,
                                            "y": 18.4430658395037
                                        },
                                        {
                                            "x": -31.5069041424855,
                                            "y": 68.1368821292776
                                        },
                                        {
                                            "x": 96.8260956573944,
                                            "y": 67.3684210526316
                                        },
                                        {
                                            "x": 76.0776465879528,
                                            "y": 8.70922553532119
                                        },
                                        {
                                            "x": 65.8314988993396,
                                            "y": 0.256153692215328
                                        },
                                        {
                                            "x": 56.3538122873724,
                                            "y": 0.512307384430656
                                        },
                                        {
                                            "x": 54.3045827496498,
                                            "y": 0.512307384430656
                                        },
                                        {
                                            "x": 46.1076645987593,
                                            "y": 6.91614968981389
                                        },
                                        {
                                            "x": 43.8022813688213,
                                            "y": 9.7338403041825
                                        },
                                        {
                                            "x": 32.7876726035621,
                                            "y": 42.2653592155293
                                        },
                                        {
                                            "x": 19.9799879927957,
                                            "y": 7.68461076645988
                                        },
                                        {
                                            "x": 10.2461476886132,
                                            "y": 0.512307384430656
                                        }
                                    ],
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 0,
                                    "x": 31.2890740565401,
                                    "y": 59.5247569243038
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Damage"
                    },
                    {
                        "id": 138,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 128,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 139,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 140,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 141,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 142,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 143,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 144,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 145,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 146,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 147,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 148,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 101.241480727355,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 124.713667599898,
                                    "x": 1.13118972879726,
                                    "y": 1.13118972879726
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 149,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 150,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 151,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 127.541641921891,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 152,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 3,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 153,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 154,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 155,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 156,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 157,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 158,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 159,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 160,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 161,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 162,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 163,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 164,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 165,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 166,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 128,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 167,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 168,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 169,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 170,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 171,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 172,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 173,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 174,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 175,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 176,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 101.241480727355,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 124.713667599898,
                                    "x": 1.13118972879726,
                                    "y": 1.13118972879726
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 177,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 178,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 127.541641921891,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 179,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 3,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 180,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 181,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 182,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 183,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 184,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 185,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 186,
                        "type": "Ground",
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ]
                    },
                    {
                        "id": 187,
                        "type": "Ground",
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ]
                    },
                    {
                        "id": 188,
                        "type": "Ground",
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ]
                    },
                    {
                        "id": 189,
                        "type": "Ground",
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ]
                    },
                    {
                        "id": 190,
                        "type": "Ground",
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ]
                    },
                    {
                        "id": 191,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 192,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 193,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 194,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 128,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 195,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 196,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 197,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 198,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 199,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 200,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 201,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 202,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 203,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 204,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 101.241480727355,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 124.713667599898,
                                    "x": 1.13118972879726,
                                    "y": 1.13118972879726
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 205,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 206,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 207,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 127.541641921891,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 208,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 3,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 209,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 210,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 211,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 212,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 213,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 214,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 215,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 216,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 217,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 218,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 219,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 220,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 221,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 222,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 128,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 223,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 224,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 225,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 226,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 227,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 228,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 229,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 230,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 231,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 232,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 101.241480727355,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 124.713667599898,
                                    "x": 1.13118972879726,
                                    "y": 1.13118972879726
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 233,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 234,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 235,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 127.541641921891,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 236,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 3,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 237,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 238,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 239,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 240,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 241,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 242,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 243,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 244,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 245,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 246,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 247,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 248,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 249,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 250,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 128,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 251,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 252,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 253,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 254,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 255,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 256,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 257,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 258,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 259,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 260,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 101.241480727355,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 124.713667599898,
                                    "x": 1.13118972879726,
                                    "y": 1.13118972879726
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 261,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 262,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 263,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 127.541641921891,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 264,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 3,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 265,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 266,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 267,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 268,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 269,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 270,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 271,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 272,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 273,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 274,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 275,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 276,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 277,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 278,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 128,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 279,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 280,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 281,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 282,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 283,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 284,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 285,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 286,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            },
                            {
                                "name": "label",
                                "type": "string",
                                "value": "Ground"
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 287,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 288,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 101.241480727355,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 124.713667599898,
                                    "x": 1.13118972879726,
                                    "y": 1.13118972879726
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 289,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 290,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 291,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 127.541641921891,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 292,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 3,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 293,
                        "objectgroup": {
                            "draworder": "index",
                            "name": "",
                            "objects": [
                                {
                                    "height": 103.50386018495,
                                    "id": 1,
                                    "name": "",
                                    "rotation": 0,
                                    "type": "",
                                    "visible": true,
                                    "width": 128,
                                    "x": 0,
                                    "y": 0
                                }
                            ],
                            "opacity": 1,
                            "type": "objectgroup",
                            "visible": true,
                            "x": 0,
                            "y": 0
                        },
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 294,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 295,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 296,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 297,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 298,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 299,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 300,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 301,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 302,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 303,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 304,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    },
                    {
                        "id": 305,
                        "properties": [
                            {
                                "name": "collides",
                                "type": "bool",
                                "value": true
                            }
                        ],
                        "type": "Ground"
                    }
                ],
                "tilewidth": 128
            }],
        "tilewidth": 128,
        "type": "map",
        "version": "1.10",
        "width": width
    }
}
