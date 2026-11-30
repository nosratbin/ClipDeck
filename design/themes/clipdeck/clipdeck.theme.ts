// The clipdeck theme. `astryx experimental theme editor` wrote this file once and never changes it again.
// The checked settings live in clipdeck.settings.json and the generated clipdeck.settings.ts;
// change them with `astryx experimental theme editor set clipdeck ...`. Add your own changes below: they win over the settings.
import {defineTheme} from '@astryxdesign/core/theme';
import {clipdeckSettings} from './clipdeck.settings';

export const clipdeckTheme = defineTheme({
  extends: clipdeckSettings,
  name: 'clipdeck',
});
