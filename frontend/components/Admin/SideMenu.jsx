import { React, PropTypes } from 'perun-core'
import { getConsoleSideMenuItems } from './config'
const { items, labels, actions } = getConsoleSideMenuItems()
import { getMainLabel } from '../../helpers/labels'
import { strcmp } from '../../helpers/utils'
import icons from '../../svg/icons'

const SideMenu = ({ selectedSideMenuItem, handleSideMenuClick, context }) => {
  const generateSideMenuItems = () => {
    return items.map((item, index) => (
      <li key={item} id={item}
        className={strcmp(selectedSideMenuItem, item) ? `list-item-side list-item-active-side` : 'list-item-side'}
        onClick={() => handleSideMenuClick(actions[index], item)}
      >{icons[item]}{getMainLabel(labels[index], context)}</li>
    ))
  }

  return <ul className={`text-white mt-3 list-side`}>
    {generateSideMenuItems()}
  </ul>
}

SideMenu.propTypes = {
  selectedSideMenuItem: PropTypes.string,
  handleSideMenuClick: PropTypes.func.isRequired,
  context: PropTypes.object.isRequired
}

export default SideMenu
