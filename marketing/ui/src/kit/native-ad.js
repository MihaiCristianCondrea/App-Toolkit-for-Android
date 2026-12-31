import {html} from 'lit';
import {entrance} from 'material-next-web-components/toolkit.js';
import {MORE_APPS} from '../config/catalog.js';
import {asset, shapeMaskStyle, shapeUrl} from './assets.js';

/** Static native-ad layout for the prototype's Show ads switch; no network ad request. */
export const nativeAdPreview = () => html`
  <section class="qt-section" aria-label="Sponsored content" data-native-ad>
    <h2 class="qt-section__title"><md-icon class="sc-rounded" aria-hidden="true">campaign</md-icon>Sponsored content</h2>
    <div class="qt-ad">
      <div class="qt-ad__face" style=${shapeMaskStyle(shapeUrl('cookie_9sided'))}><md-icon>apps</md-icon></div>
      <div class="qt-ad__text">
        <h3 class="qt-ad__headline">Advertiser app name</h3>
        <p class="qt-ad__body">One short line from the advertiser about what the app does.</p>
        <div class="qt-ad__meta"><md-icon>star</md-icon>4.6 · Free</div>
      </div>
      <md-filled-button class="qt-ad__cta">Install</md-filled-button>
    </div>
  </section>`;

/**
 * TitledNativeAd.kt: an ad as a group of its own, for a page made of titled groups. The heading is the label that says
 * it is an ad, so the tile needs no badge. AdChoices sits at the end of the heading.
 */
export const sponsoredGroup = ({order = 0} = {}) => {
  const {name, description, icon} = MORE_APPS.find((app) => !app.installed);
  return html`
    <aside class="tk-section" aria-label="Sponsored content" data-native-ad ${entrance(order)}>
      <div class="tk-section__title tk-sponsored__title">Sponsored content<md-icon class="tk-sponsored__choices" aria-hidden="true">play_arrow</md-icon></div>
      <div class="tk-sponsored">
        <img src=${asset(icon)} alt="">
        <div class="tk-sponsored__text"><strong>${name}</strong><span>${description}</span></div>
        <button type="button">Install</button>
      </div>
    </aside>`;
};
