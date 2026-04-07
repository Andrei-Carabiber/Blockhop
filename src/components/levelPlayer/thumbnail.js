import StartGame from "./main";

/**
 * Generates a thumbnail image (Blob) from a Phaser scene.
 *
 * @param {object} config Base Phaser game config
 * @param {number} width Canvas width
 * @param {number} height Canvas height
 * @param {object} mapData Tilemap JSON data
 * @param {HTMLElement} parentEl DOM element to mount the game
 * @returns {Promise<Blob>}
 */
export function generateThumbnail({
  width,
  height,
  mapData,
}) {
  return new Promise((resolve, reject) => {
    // Create a temporary container that's hidden from view
    const tempContainer = document.createElement("div");
    tempContainer.style.position = "absolute";
    tempContainer.style.left = "-9999px";
    tempContainer.style.top = "-9999px";
    tempContainer.style.width = width + "px";
    tempContainer.style.height = height + "px";
    document.body.appendChild(tempContainer);

    let game = StartGame(tempContainer, width, height, mapData, true);

    game.events.once("ready", () => {
      const scene = game.scene.getScene("main");

      scene.events.once("create", () => {
        scene.time.delayedCall(0, () => {
          requestAnimationFrame(() => {
            requestAnimationFrame(() => {
              scene.game.renderer.snapshot((image) => {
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
              });
            });
          });
        });
      });
    });
  });
}