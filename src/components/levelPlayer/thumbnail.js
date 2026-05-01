import StartGame from "./main";
import { THEMES, DEFAULT_THEME } from "./mechanics/themes.js";


/**
 * 
 * @param {object} mapData Tilemap JSON data
 * @returns {object} x, y (starting coordinates of crop), width, height
 */
function generateCrop(mapData) {
  // World Layer 1D array treated as 2D matrix.
  let data = mapData.layers[0].data;

  let row = 0;
  let col = 0;

  let min_row = Infinity;
  let max_row = 0;

  let min_col = Infinity;
  let max_col = 0;

  for (let i = 0; i < data.length;) {
    const row_length = i + mapData.width;
    for (; i <= row_length; i++) {
      if (data[i] !== 0) {
        row = Math.floor(i / mapData.width);
        col = i % mapData.width;

        if (col < min_col) min_col = col;
        if (row > max_row) max_row = row;

        if (col > max_col) max_col = col;
        if (row < min_row) min_row = row;
      }
    }
  }

  if (min_row > 0) min_row = min_row + 1;

  // Convert to px, as Object Layer uses this.
  let min_col_in_px = min_col * mapData.tilewidth;
  let max_row_in_px = max_row * mapData.tileheight;

  let max_col_in_px = max_col * mapData.tilewidth;
  let min_row_in_px = min_row * mapData.tileheight;

  // Object Layer
  const objectLayer = mapData.layers[1].objects;
  objectLayer.forEach(object => {
    const x = object["x"];
    const y = object["y"];
    const gid = object["gid"]

    // Handling door (occupies two rows)
    let additional_rows = 0;
    if (gid == 115 || gid == 116) {
      additional_rows = mapData.tileheight;
    };

    if (x < min_col_in_px) min_col_in_px = x;
    if (x > max_col_in_px) max_col_in_px = x;
    if (y - additional_rows < min_row_in_px) min_row_in_px = y - additional_rows;
    if (y > max_row_in_px) max_row_in_px = y;
  });

  if (max_row_in_px < mapData.height * mapData.tileheight) max_row_in_px = max_col_in_px - mapData.tileheight;
  if (max_col_in_px < mapData.width * mapData.tilewidth) max_col_in_px = max_col_in_px + mapData.tilewidth;

  if (min_row_in_px > 0) min_row_in_px = min_row_in_px - mapData.tileheight;
  if (min_col_in_px > 0) min_col_in_px = min_col_in_px - mapData.tilewidth;

  return {
    x: min_col_in_px,
    y: min_row_in_px,
    width: max_col_in_px - min_col_in_px,
    height: max_row_in_px - min_row_in_px
  }
}

/**
 * Generates a thumbnail image (Blob) from a Phaser scene.
 *
 * @param {number} width Canvas width
 * @param {number} height Canvas height
 * @param {object} mapData Tilemap JSON data
 * @param {string} theme Level theme key
 * @returns {Promise<Blob>}
 */
export function generateThumbnail({
  width,
  height,
  mapData,
  theme,
}) {
  return new Promise((resolve, reject) => {

    const assets = THEMES[theme] ?? DEFAULT_THEME;
    const themedMapData = {
      ...mapData,
      tilesets: mapData.tilesets?.map((tilesetData) => ({
        ...tilesetData,
        image: `${assets.tiles}.png`,
      })),
    };

    const renderScale = 0.25;

    // Calculate canvas dimensions based on tilemap size to maintain aspect ratio
    const { x, y, width: cropWidth, height: cropHeight } = generateCrop(themedMapData);

    // Scaling values
    const scaledWidth = themedMapData.width * themedMapData.tilewidth * renderScale;
    const scaledHeight = themedMapData.height * themedMapData.tileheight * renderScale;
    const scaledX = x * renderScale;
    const scaledY = y * renderScale;
    const scaledCropWidth = cropWidth * renderScale;
    const scaledCropHeight = cropHeight * renderScale;

    // Create a temporary container that's hidden from view
    const tempContainer = document.createElement("div");
    tempContainer.style.position = "absolute";
    tempContainer.style.left = "-9999px";
    tempContainer.style.top = "-9999px";
    tempContainer.style.width = scaledWidth + "px";
    tempContainer.style.height = scaledHeight + "px";
    document.body.appendChild(tempContainer);

    let game = StartGame(tempContainer, scaledWidth, scaledHeight, themedMapData, true, theme);

    game.events.once("ready", () => {
      const scene = game.scene.getScene("main");

      scene.events.once("create", () => {
        scene.time.delayedCall(0, () => {
          requestAnimationFrame(() => {
            requestAnimationFrame(() => {
              game.renderer.snapshotArea(scaledX, scaledY, scaledCropWidth, scaledCropHeight, (image) => {
                if (!image) {
                  reject(new Error("Snapshot failed"));
                  game.destroy(true);
                  document.body.removeChild(tempContainer);
                  return;
                }

                fetch(image.src)
                  .then((res) => res.blob())
                  .then((blob) => {
                    game.destroy(true);
                    document.body.removeChild(tempContainer);
                    resolve(blob);
                  })
                  .catch((err) => {
                    reject(err);
                    game.destroy(true);
                    document.body.removeChild(tempContainer);
                  });
              }, 'image/jpeg');
            });
          });
        });
      });
    });
  });
}