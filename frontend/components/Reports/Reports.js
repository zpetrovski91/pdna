import {
    React, PropTypes, connect,
} from 'perun-core'
import { BackButton } from '../Misc';
const { useState } = React
import icons from '../../svg/icons'
import { getMainLabel } from '../../helpers/labels';
import Valuations from './Valuations'
import GeneralReports from './GeneralReports';

const Reports = (props, context) => {

    const [sideMenuItems] = useState(['general-reports', 'valuations']);
    const [sideMenuLabels] = useState(['reports_general', 'valuations']);
    const [subMenuItems] = useState({
        'general-reports': ['sendai_type', 'label_translations', 'entity_type'],
    });
    const [subMenuLabels] = useState({
        'general-reports': ['sendai_type', 'label_translations', 'entity_type'],  
    });

    const [selectedSideMenuItem, setSelectedSideMenuItem] = useState('general-reports');
    const [selectedSubMenuItem, setSelectedSubMenuItem] = useState('sendai_type');

    const handleSideMenuClick = (item) => {
        setSelectedSideMenuItem(item);
        if (item === 'general-reports') {
            setSelectedSubMenuItem(subMenuItems[item][0]);
        } else {
            setSelectedSubMenuItem(null);
        }
    }

    const handleSubMenuClick = (parentItem, subItem) => {
        setSelectedSideMenuItem(parentItem);
        setSelectedSubMenuItem(subItem);
    }

    const generateSideMenuItems = () => {
        return sideMenuItems.map((item, index) => (
            <React.Fragment key={item}>
                <li
                    id={item}
                    className={selectedSideMenuItem === item && !selectedSubMenuItem ? `list-item-side list-item-active-side` : 'list-item-side'}
                    onClick={() => handleSideMenuClick(item)}
                >
                    {icons[item]}{getMainLabel(sideMenuLabels[index], context)}
                </li>
                {item === 'general-reports' && selectedSideMenuItem === item && (
                    subMenuItems[item].map((subItem, subIndex) => (
                        <li
                            key={subItem}
                            id={subItem}
                            style={{
                                paddingLeft: "20px",
                                fontSize: "15px",
                                paddingTop: "5px",
                                paddingBottom: "5px"
                            }}
                            className={selectedSubMenuItem === subItem ? `list-item-side list-item-active-side` : 'list-item-side'}
                            onClick={() => handleSubMenuClick(item, subItem)}
                        >
                            {icons[subItem]}{getMainLabel(subMenuLabels[item][subIndex], context)}
                        </li>
                    ))
                )}
            </React.Fragment>
        ));
    }

    return (
        <div className='reports-main-container'>
            <div className="reports-side-menu">
                <BackButton to='/main/dala' id='reports-back' />
                <div className='reports-list'>{generateSideMenuItems()}</div>
            </div>
            <div className="reports-content">
                {selectedSideMenuItem === "general-reports" && selectedSubMenuItem === 'sendai_type' && <GeneralReports selectedSubMenuItem={selectedSubMenuItem} />}
                {selectedSideMenuItem === "general-reports" && selectedSubMenuItem === 'label_translations' && <GeneralReports selectedSubMenuItem={selectedSubMenuItem} />}
                {selectedSideMenuItem === "general-reports" && selectedSubMenuItem === 'entity_type' && <GeneralReports selectedSubMenuItem={selectedSubMenuItem} />} 
                {selectedSideMenuItem === 'valuations' && <Valuations />}
            </div>
        </div>
    );
}

Reports.contextTypes = {
    intl: PropTypes.object.isRequired
}

const mapStateToProps = state => ({
    svSession: state.security.svSession,
    selectedGridRows: state.selectedGridRows.selectedGridRows,
})

export default connect(mapStateToProps)(Reports);