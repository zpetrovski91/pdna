import { React, PropTypes } from 'perun-core'
import { getSubsectors } from './config'
import { strcmp } from '../../helpers/utils'
import { getTableLabel } from '../../helpers/labels'
import icons from '../../svg/icons'

const SubsectorsContainer = ({ selectedSubsector, tableName, handleSubsectorSelection, context }) => {
  const generateSubsectorsContainer = () => {
    const { subsectors, subsectorValues } = getSubsectors()
    return <ul className='nav nav-pills'>
      {subsectors.map((subsector, index) => (
        <li key={index} id={subsector} className={`nav-item subSectorsHolder-main`}>
          <button className={`nav-link h5 mb-0 d-flex justify-content-center align-items-center ${strcmp(selectedSubsector, subsector) ? 'active' : ''}`.trim()}
            onClick={() => handleSubsectorSelection(subsector, subsectorValues[index])}
          >{icons[subsector]}{getTableLabel(tableName.toLowerCase(), subsector, context)}
          </button>
        </li>
      ))}
    </ul>
  }

  return generateSubsectorsContainer()
}

SubsectorsContainer.propTypes = {
  selectedSubsector: PropTypes.string,
  tableName: PropTypes.string,
  handleSubsectorSelection: PropTypes.func,
  context: PropTypes.object
}

export default SubsectorsContainer
