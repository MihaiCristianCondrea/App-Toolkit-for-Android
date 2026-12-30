import { html, nothing } from "lit";
import { entrance } from "material-next-web-components/toolkit.js";
import { asset } from "./assets.js";

/**
 * MoreAppsSection.kt over the library's AppShowcase: the section's title with "View all", then the developer's apps as
 * filled cards in a row that snaps. An installed app opens; one that is not opens its details. Without apps, while they
 * load or when they failed, the section is not there.
 */
export const moreApps = (apps) =>
  apps?.length
    ? html`
        <section class="qt-section qt-more-apps" aria-labelledby="qt-more-apps-title">
          <div class="qt-more-apps__heading" ${entrance()}>
            <h2 class="qt-section__title" id="qt-more-apps-title"><md-icon class="sc-rounded" aria-hidden="true">apps</md-icon>More apps</h2>
            <md-text-button trailing-icon aria-label="View all apps on Google Play">View all<md-icon slot="icon">open_in_new</md-icon></md-text-button>
          </div>
          <div class="qt-more-apps__row" role="list" data-entrance>
            ${apps.map((app) => html`
              <md-filled-card class="qt-app-card" role="listitem" ${entrance()}>
                <div class="qt-app-card__top">
                  <img class="qt-app-card__icon" src=${asset(app.icon)} alt="" width="64" height="64" />
                  <div class="qt-app-card__text">
                    <h3>${app.name}</h3>
                    <p class="qt-app-card__category">${app.category}</p>
                  </div>
                </div>
                <p class="qt-app-card__description">${app.description}</p>
                <md-filled-tonal-button class="qt-app-card__action" aria-label=${app.installed ? `Open ${app.name}` : `Open details: ${app.name}`}>
                  <md-icon slot="icon">${app.installed ? "open_in_new" : "store"}</md-icon>${app.installed ? "Open" : "Open details"}
                </md-filled-tonal-button>
              </md-filled-card>`)}
          </div>
        </section>`
    : nothing;
