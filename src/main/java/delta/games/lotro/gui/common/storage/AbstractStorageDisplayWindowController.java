package delta.games.lotro.gui.common.storage;

import java.util.ArrayList;
import java.util.List;

import delta.common.ui.swing.tables.panel.FilterUpdateListener;
import delta.common.ui.swing.windows.DefaultWindowController;
import delta.common.ui.swing.windows.WindowController;
import delta.games.lotro.character.events.CharacterEvent;
import delta.games.lotro.character.storage.StoredItem;
import delta.games.lotro.gui.character.storage.StorageDisplayPanelController;
import delta.games.lotro.gui.character.storage.StorageFilter;
import delta.games.lotro.gui.character.storage.StorageFilterController;
import delta.games.lotro.gui.character.storage.own.StorageButtonsPanelController;
import delta.games.lotro.utils.events.EventsManager;
import delta.games.lotro.utils.events.GenericEventsListener;

/**
 * Base class for controllers for a "storage" window (character or account).
 * @author DAM
 */
public abstract class AbstractStorageDisplayWindowController extends DefaultWindowController implements GenericEventsListener<CharacterEvent>,FilterUpdateListener
{
  // Data
  protected StorageFilter _filter;
  protected List<StoredItem> _items;
  // Controllers
  protected StorageDisplayPanelController _panelController;
  protected StorageFilterController _filterController;
  protected StorageButtonsPanelController _buttonsController;

  /**
   * Constructor.
   * @param parent Parent controller.
   */
  protected AbstractStorageDisplayWindowController(WindowController parent)
  {
    super(parent);
    _filter=new StorageFilter();
    _items=new ArrayList<StoredItem>();
    EventsManager.addListener(CharacterEvent.class,this);
  }

  @Override
  public void filterUpdated()
  {
    _panelController.filterUpdated();
    _buttonsController.filterUpdated();
  }

  /**
   * Release all managed resources.
   */
  @Override
  public void dispose()
  {
    // Listeners
    EventsManager.removeListener(CharacterEvent.class,this);
    // Data
    _filter=null;
    _items=null;
    // Controllers
    if (_panelController!=null)
    {
      _panelController.dispose();
      _panelController=null;
    }
    if (_filterController!=null)
    {
      _filterController.dispose();
      _filterController=null;
    }
    if (_buttonsController!=null)
    {
      _buttonsController.dispose();
      _buttonsController=null;
    }
    super.dispose();
  }
}
