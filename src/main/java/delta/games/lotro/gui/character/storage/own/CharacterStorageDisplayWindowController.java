package delta.games.lotro.gui.character.storage.own;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

import delta.common.ui.swing.GuiFactory;
import delta.common.ui.swing.windows.WindowController;
import delta.games.lotro.character.CharacterFile;
import delta.games.lotro.character.events.CharacterEvent;
import delta.games.lotro.character.events.CharacterEventType;
import delta.games.lotro.character.storage.CharacterStorage;
import delta.games.lotro.character.storage.StorageUtils;
import delta.games.lotro.character.storage.StoragesIO;
import delta.games.lotro.gui.character.storage.StorageDisplayPanelController;
import delta.games.lotro.gui.character.storage.StorageFilterController;
import delta.games.lotro.gui.common.storage.AbstractStorageDisplayWindowController;
import delta.games.lotro.gui.utils.l10n.Labels;

/**
 * Controller for a "character storage" window.
 * @author DAM
 */
public class CharacterStorageDisplayWindowController extends AbstractStorageDisplayWindowController
{
  /**
   * Window identifier.
   */
  public static final String IDENTIFIER="CHARACTER_STORAGE";

  // Data
  private CharacterFile _toon;
  // Controllers
  private StorageSummaryPanelController _summaryController;
  private DetailedStorageAccessPanelController _detailedAccessController;

  /**
   * Constructor.
   * @param parent Parent controller.
   * @param toon Character file.
   */
  public CharacterStorageDisplayWindowController(WindowController parent, CharacterFile toon)
  {
    super(parent);
    _toon=toon;
    updateContents();
  }

  @Override
  protected JComponent buildContents()
  {
    JPanel panel=GuiFactory.buildPanel(new GridBagLayout());
    // Summary
    _summaryController=new StorageSummaryPanelController();
    // Display
    _panelController=new StorageDisplayPanelController(this,_filter);
    // Details
    _detailedAccessController=new DetailedStorageAccessPanelController(this,_toon);
    // Table
    JPanel tablePanel=_panelController.getPanel();
    // Buttons
    _buttonsController=new StorageButtonsPanelController(this,_filter,_items);
    // Filter
    _filterController=new StorageFilterController(_filter,this);
    JPanel filterPanel=_filterController.getPanel();
    TitledBorder filterBorder=GuiFactory.buildTitledBorder(Labels.getLabel("shared.title.filter"));
    filterPanel.setBorder(filterBorder);
    // Whole panel
    GridBagConstraints c=new GridBagConstraints(0,0,1,1,0,0,GridBagConstraints.NORTHWEST,GridBagConstraints.NONE,new Insets(0,0,0,0),0,0);
    panel.add(_summaryController.getPanel(),c);
    c=new GridBagConstraints(1,0,1,1,0,0,GridBagConstraints.NORTHWEST,GridBagConstraints.NONE,new Insets(0,0,0,0),0,0);
    panel.add(_detailedAccessController.getPanel(),c);
    // Buttons panel
    JPanel buttonsPanel=_buttonsController.getPanel();
    // - filter+buttons panel
    JPanel filterAndButtonsPanel=GuiFactory.buildPanel(new GridBagLayout());
    {
      c=new GridBagConstraints(0,0,1,1,1.0,0,GridBagConstraints.WEST,GridBagConstraints.HORIZONTAL,new Insets(0,0,0,0),0,0);
      filterAndButtonsPanel.add(filterPanel,c);
      c=new GridBagConstraints(1,0,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE,new Insets(0,5,0,5),0,0);
      filterAndButtonsPanel.add(buttonsPanel,c);
    }
    c=new GridBagConstraints(0,1,2,1,1,0,GridBagConstraints.WEST,GridBagConstraints.HORIZONTAL,new Insets(0,0,0,0),0,0);
    panel.add(filterAndButtonsPanel,c);
    c=new GridBagConstraints(0,2,2,1,1,1,GridBagConstraints.WEST,GridBagConstraints.BOTH,new Insets(0,0,0,0),0,0);
    panel.add(tablePanel,c);
    return panel;
  }

  @Override
  protected JDialog build()
  {
    JDialog dialog=super.build();
    dialog.setMinimumSize(new Dimension(900,350));
    dialog.setSize(900,700);
    dialog.setResizable(true);
    return dialog;
  }

  @Override
  public String getWindowIdentifier()
  {
    return IDENTIFIER;
  }

  /**
   * Handle character events.
   * @param event Source event.
   */
  @Override
  public void eventOccurred(CharacterEvent event)
  {
    CharacterEventType type=event.getType();
    if (type==CharacterEventType.CHARACTER_STORAGE_UPDATED)
    {
      CharacterFile toon=event.getToonFile();
      if (toon==_toon)
      {
        updateContents();
      }
    }
  }

  /**
   * Update contents.
   */
  private void updateContents()
  {
    // Title
    String name=_toon.getName();
    String serverName=_toon.getServerName();
    String title=Labels.getLabel("character.storage.window.title",new Object[]{name,serverName});
    getDialog().setTitle(title);
    // Update storage
    CharacterStorage characterStorage=StoragesIO.loadCharacterStorage(_toon);
    _summaryController.update(characterStorage);
    _detailedAccessController.update(characterStorage);
    _items=StorageUtils.buildCharacterItems(_toon,characterStorage);
    _panelController.update(_items);
    _buttonsController.update(_items);
    _filterController.update(_items);
  }

  /**
   * Release all managed resources.
   */
  @Override
  public void dispose()
  {
    super.dispose();
    // Data
    _toon=null;
    // Controllers
    if (_summaryController!=null)
    {
      _summaryController.dispose();
      _summaryController=null;
    }
    if (_detailedAccessController!=null)
    {
      _detailedAccessController.dispose();
      _detailedAccessController=null;
    }
  }
}
