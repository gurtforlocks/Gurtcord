import TableRowAssetIcon from '@valenced/components/TableRowAssetIcon'
import { Stores } from '@valenced/discord/flux'
import ValencedIcon from '~assets/ValencedIcon'
import { Setting } from '../constants'
import { CopyableSetting } from './shared'
import type { SettingsItem } from '@valenced/discord/modules/settings'

const getToken = (): string => {
    try {
        const store = Stores.AuthenticationStore as unknown as {
            getToken?(): string | null
        }
        return store?.getToken?.() ?? 'Token not available'
    } catch {
        return 'Token not available'
    }
}

// Tap to copy. Anyone with this token has full access to the account.
const AccountTokenSetting: SettingsItem = CopyableSetting(
    {
        parent: Setting.Valenced,
        IconComponent: () => <TableRowAssetIcon id={ValencedIcon} />,
        useTitle: () => 'Account token (tap to copy, keep secret)',
        useDescription: () => 'Tap to copy',
    },
    getToken,
)

export default AccountTokenSetting
