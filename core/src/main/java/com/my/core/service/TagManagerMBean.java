package com.my.core.service;

import com.adobe.granite.jmx.annotation.Description;
import com.adobe.granite.jmx.annotation.Name;

@Description ("Tag Manager MBean, which supports (provides) basic operations on tags.")
public interface TagManagerMBean {

    @Description ("Creates a new tag.")
    String createTag(
            @Name ("path")
            @Description ("* (required) The path of the new tag. Text (string) input field. Should be a relative path in a valid format, e.g., 'category-tag/subcategory-tag/tag-name'. Each segment (part) of the path represents a tag; if it does not exist, it will be created.")
            String path,

            @Name ("title")
            @Description ("(optional) The title of the new tag. Plain text (string) input field. Can be omitted. If not provided, by default, the name of the last segment (part) of the path will be used as the title.")
            String title,

            @Name ("description")
            @Description ("(optional) The description of the new tag. Plain text (string) input field. Can be omitted.")
            String description
    );

    @Description ("Delete tag.")
    String deleteTag(
            @Name ("path")
            @Description ("* (required) The path to the tag to be removed. Text (string) input field. Should be a relative path in a valid format, e.g., 'category-tag/subcategory-tag/tag-name'. The last segment (part) represents the tag that will be removed. For example, if you enter `category-tag/subcategory-tag` and use the previously given path example, the tag named `subcategory-tag` and all its sub-tags (like `tag-name`) will be deleted, while the `category-tag` tag will stay.")
            String path
    );

    @Description ("Merge tags.")
    String mergeTag(
            @Name ("path1")
            @Description ("* (required) The path to the first tag. Text (string) input field. This tag will be merged into the second tag and then removed. Its content (such as references or metadata) will be transferred to the second tag.")
            String path1,

            @Name ("path2")
            @Description ("* (required) The path to the second tag. Text (string) input field. This tag will receive the content of the first tag and remain after the merge.")
            String path2
    );

    @Description ("Move tag.")
    String moveTag(
            @Name ("targetTagPath")
            @Description ("* (required) The path to the tag that should be moved. Text (string) input field. This is the full relative path of the tag that will be relocated.")
            String targetTagPath,

            @Name ("destinationPath")
            @Description ("* (required) The destination path where the tag should be moved. Text (string) input field. This must be a valid, existing tag path where the target tag will be placed. The final segment of the destination path will be used as the new name of the moved tag. For example, moving 'category-tag/subcategory1-tag/tag-name' to 'category-tag/subcategory2-tag' will treat 'subcategory2-tag' as the new name; if it already exists, a sibling with a modified name like 'subcategory2-tag0' will be created. To rename the tag correctly, use a path like 'category-tag/subcategory2-tag/tag-name-moved'. If any parent segment in the destination path (e.g., 'non-existent-tag' in 'category-tag/subcategory2-tag/non-existent-tag/tag-name-moved') does not exist, the operation will fail. If the source and destination paths are the same, the tag will not be moved.")
            String destinationPath
    );

    @Description ("Edit tag.")
    String editTag(
            @Name ("targetTagPath")
            @Description ("* (required) The path to the tag that should be edited. Text (string) input field. This is the full relative path of the tag whose title and/or description will be updated.")
            String targetTagPath,

            @Name ("newTitle")
            @Description ("The new title for the tag. Plain text (string) input field. If this is provided as an empty/blank string, the existing title will be overwritten with an empty/blank value. If the provided value matches the current title, no update will be performed.")
            String newTitle,

            @Name ("newDescription")
            @Description ("The new description for the tag. Plain text (string) input field. If this is provided as an empty/blank string, the existing description will be overwritten with an empty/blank value. If the provided value matches the current description, no update will be performed.")
            String newDescription
    );
}
