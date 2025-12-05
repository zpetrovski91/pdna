import { React, PropTypes, connect } from 'perun-core'
import { getTableLabel } from '../../helpers/labels'
import icons from '../../svg/icons'

const SearchForm = ({ name, category, tableName, categories, onChange, handleSearchByTheEnterKey, handleSearch, context }) => {
  const searchForm = () => {
    return <div id='search-form' className={'form-sm'}>
      <div id='search-values' className={'values-container-secondary-sm'}>
        <div id='name-search-input' className='mr-2'>
          <label htmlFor='name' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'name', context)}
          </label>
          <input type='text' name='name' id='name' className='form-control' style={{ borderTopRightRadius: '0', borderBottomRightRadius: '0' }}
            value={name} onChange={onChange} onKeyDown={handleSearchByTheEnterKey}
          />
        </div>
        <div id='category-search-input' className='mr-0'>
          <label htmlFor='category' className={`control-label input-label-sm`}>
            {getTableLabel(tableName.toLowerCase(), 'category', context)}
          </label>
          <select id='category' name='category' className='form-control no-border-radius'
            onChange={onChange} onKeyDown={handleSearchByTheEnterKey} value={category}
          ><option selected value='0'>Select a category</option>
            {categories && Object.keys(categories).map((key, index) => (
              <option key={key} value={key}>{Object.values(categories)[index]}</option>
            ))}
          </select>
        </div>
        <div id='search-button-container'>
          <button id='search' className={`button-secondary-sm no-border-radius no-border`} onClick={handleSearch}>{icons.search}</button>
        </div>
      </div>
    </div>
  }

  return searchForm()
}

SearchForm.propTypes = {
  name: PropTypes.string,
  category: PropTypes.string,
  tableName: PropTypes.string,
  categories: PropTypes.object,
  onChange: PropTypes.func,
  handleSearchByTheEnterKey: PropTypes.func,
  handleSearch: PropTypes.func,
  context: PropTypes.object
}

const mapStateToProps = state => ({
  categories: state.assetCategories.categories
})

export default connect(mapStateToProps)(SearchForm)
